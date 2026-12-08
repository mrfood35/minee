package dev.jaseclient;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Scans chunks as they load, remembers storage blocks, and flags "sus" chunks. */
public final class SusChunks {

    // Thresholds (block entities in ONE chunk)
    public static final int STORAGE_LIMIT = 60;  // chests, trapped chests, barrels, shulker boxes
    public static final int HOPPER_LIMIT = 25;
    public static final int SPAWNER_LIMIT = 3;

    public record Hit(BlockPos pos, float r, float g, float b) { }

    public record Entry(boolean sus, List<Hit> storage) { }

    private static final Map<Long, Entry> CHUNKS = new ConcurrentHashMap<>();
    private static ClientLevel trackedLevel;

    private SusChunks() { }

    public static Collection<Entry> entries() {
        return CHUNKS.values();
    }

    public static void onLoad(ClientLevel level, LevelChunk chunk) {
        // New world or dimension: forget the old one.
        if (level != trackedLevel) {
            CHUNKS.clear();
            trackedLevel = level;
        }

        int storage = 0, hoppers = 0, spawners = 0;
        List<Hit> hits = new ArrayList<>();

        for (BlockEntity be : chunk.getBlockEntities().values()) {
            var key = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(be.getType());
            if (key == null) continue;
            switch (key.getPath()) {
                case "chest" -> { storage++; hits.add(new Hit(be.getBlockPos(), 1.0f, 0.60f, 0.10f)); }
                case "trapped_chest" -> { storage++; hits.add(new Hit(be.getBlockPos(), 1.0f, 0.15f, 0.15f)); }
                case "barrel" -> { storage++; hits.add(new Hit(be.getBlockPos(), 0.90f, 0.80f, 0.20f)); }
                case "shulker_box" -> { storage++; hits.add(new Hit(be.getBlockPos(), 0.70f, 0.30f, 1.0f)); }
                case "hopper" -> hoppers++;
                case "mob_spawner", "spawner" -> spawners++;
                default -> { }
            }
        }

        boolean sus = storage >= STORAGE_LIMIT || hoppers >= HOPPER_LIMIT || spawners >= SPAWNER_LIMIT;
        int mx = chunk.getPos().getMiddleBlockX();
        int mz = chunk.getPos().getMiddleBlockZ();
        CHUNKS.put(key(mx, mz), new Entry(sus, List.copyOf(hits)));

        if (sus && JaseConfig.susAlerts) {
            StringBuilder reasons = new StringBuilder();
            if (storage >= STORAGE_LIMIT) reasons.append(storage).append(" storage blocks, ");
            if (hoppers >= HOPPER_LIMIT) reasons.append(hoppers).append(" hoppers, ");
            if (spawners >= SPAWNER_LIMIT) reasons.append(spawners).append(" spawners, ");
            reasons.setLength(reasons.length() - 2);
            alert("[Jase] Sus chunk near X " + mx + ", Z " + mz + ": " + reasons);
        }
    }

    public static void onUnload(LevelChunk chunk) {
        CHUNKS.remove(key(chunk.getPos().getMiddleBlockX(), chunk.getPos().getMiddleBlockZ()));
    }

    private static long key(int x, int z) {
        return (((long) x) << 32) | (z & 0xFFFFFFFFL);
    }

    static void alert(String message) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        mc.player.displayClientMessage(Component.literal(message).withStyle(ChatFormatting.RED), false);
    }
}
