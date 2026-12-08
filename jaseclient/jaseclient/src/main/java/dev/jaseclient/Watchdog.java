package dev.jaseclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Warns about OTHER players whose movement looks impossible. Client side, so it only warns. */
public final class Watchdog {

    private static final double MAX_HORIZONTAL_PER_TICK = 0.9;  // sprint-jump is ~0.36
    private static final int SPEED_STRIKES_NEEDED = 3;
    private static final int HOVER_TICKS_NEEDED = 40;
    private static final double TELEPORT_DISTANCE = 8.0;
    private static final int ALERT_COOLDOWN_TICKS = 200;

    private static final class Track {
        double x, y, z;
        boolean hasPos;
        int speedStrikes, hoverTicks, speedCooldown, hoverCooldown;
    }

    private static final Map<UUID, Track> TRACKS = new HashMap<>();

    private Watchdog() { }

    public static void tick(Minecraft mc) {
        ClientLevel level = mc.level;
        if (!JaseConfig.watchdog || level == null || mc.player == null) {
            TRACKS.clear();
            return;
        }

        Set<UUID> present = new HashSet<>();

        for (AbstractClientPlayer p : level.players()) {
            if (p == mc.player) continue;
            UUID id = p.getUUID();
            present.add(id);
            Track t = TRACKS.computeIfAbsent(id, k -> new Track());

            if (t.speedCooldown > 0) t.speedCooldown--;
            if (t.hoverCooldown > 0) t.hoverCooldown--;

            double x = p.getX(), y = p.getY(), z = p.getZ();
            if (!t.hasPos) {
                t.x = x; t.y = y; t.z = z; t.hasPos = true;
                continue;
            }

            double dx = x - t.x, dy = y - t.y, dz = z - t.z;
            t.x = x; t.y = y; t.z = z;

            if (Math.sqrt(dx * dx + dy * dy + dz * dz) > TELEPORT_DISTANCE) {
                t.speedStrikes = 0;
                t.hoverTicks = 0;
                continue;
            }

            if (p.isSpectator() || p.isPassenger() || p.isFallFlying() || p.isAutoSpinAttack()) {
                t.speedStrikes = 0;
                t.hoverTicks = 0;
                continue;
            }

            double horizontal = Math.sqrt(dx * dx + dz * dz);
            if (horizontal > MAX_HORIZONTAL_PER_TICK) {
                t.speedStrikes++;
                if (t.speedStrikes >= SPEED_STRIKES_NEEDED && t.speedCooldown == 0) {
                    SusChunks.alert("[Jase] " + p.getName().getString() + " is moving very fast ("
                            + String.format("%.2f", horizontal) + " blocks/tick)");
                    t.speedCooldown = ALERT_COOLDOWN_TICKS;
                }
            } else {
                t.speedStrikes = 0;
            }

            boolean supported = p.onGround() || p.isInWater() || p.isInLava() || p.onClimbable();
            if (!supported && Math.abs(dy) < 0.02) {
                t.hoverTicks++;
                if (t.hoverTicks >= HOVER_TICKS_NEEDED && t.hoverCooldown == 0) {
                    SusChunks.alert("[Jase] " + p.getName().getString() + " is hovering in mid-air (possible fly)");
                    t.hoverCooldown = ALERT_COOLDOWN_TICKS;
                }
            } else {
                t.hoverTicks = 0;
            }
        }

        TRACKS.keySet().retainAll(present);
    }
}
