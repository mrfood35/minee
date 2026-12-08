package dev.jaseclient;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

/** The small info overlay in the top-left corner. */
public final class JaseHud {

    private static int frames;
    private static int fps;
    private static long lastNanos = System.nanoTime();

    private JaseHud() { }

    public static void init() {
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("jaseclient", "info_hud"), JaseHud::render);
    }

    private static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        // Count frames even when the HUD is hidden so FPS is right the moment it turns on.
        frames++;
        long now = System.nanoTime();
        if (now - lastNanos >= 1_000_000_000L) {
            fps = frames;
            frames = 0;
            lastNanos = now;
        }

        if (!JaseConfig.hudEnabled) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        List<String> lines = new ArrayList<>();
        if (JaseConfig.hudFps) lines.add("FPS: " + fps);
        if (JaseConfig.hudCoords) {
            lines.add(String.format("XYZ: %.1f %.1f %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ()));
        }
        if (JaseConfig.hudPing) {
            int ping = 0;
            var connection = mc.getConnection();
            if (connection != null) {
                var info = connection.getPlayerInfo(mc.player.getUUID());
                if (info != null) ping = info.getLatency();
            }
            lines.add("Ping: " + ping + " ms");
        }
        if (JaseConfig.hudFacing) {
            lines.add("Facing: " + mc.player.getDirection().getSerializedName());
        }
        if (lines.isEmpty()) return;

        int width = 0;
        for (String line : lines) width = Math.max(width, mc.font.width(line));
        int lineH = mc.font.lineHeight + 2;
        int x = 6, y = 6;

        graphics.fill(x - 4, y - 3, x + width + 4, y + lines.size() * lineH + 1, 0x90000000);
        graphics.fill(x - 4, y - 3, x - 2, y + lines.size() * lineH + 1, 0xFF8B5CF6);
        for (String line : lines) {
            graphics.drawString(mc.font, line, x, y, 0xFFFFFFFF, true);
            y += lineH;
        }
    }
}
