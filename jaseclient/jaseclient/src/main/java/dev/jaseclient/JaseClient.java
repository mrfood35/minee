package dev.jaseclient;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.lwjgl.glfw.GLFW;

public class JaseClient implements ClientModInitializer {

    private static KeyMapping openMenuKey;
    private static KeyMapping zoomKey;

    /** True while the zoom key is held. Read by GameRendererMixin. */
    public static boolean zooming = false;

    private static boolean nightVisionApplied = false;

    @Override
    public void onInitializeClient() {
        JaseConfig.load();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("jaseclient", "main"));
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.jaseclient.open_menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.jaseclient.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, category));

        ClientChunkEvents.CHUNK_LOAD.register((level, chunk) -> SusChunks.onLoad(level, chunk));
        ClientChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> SusChunks.onUnload(chunk));
        ClientTickEvents.END_CLIENT_TICK.register(JaseClient::tick);

        StorageEsp.init();
        JaseHud.init();
    }

    private static void tick(Minecraft mc) {
        while (openMenuKey.consumeClick()) {
            if (mc.screen == null && mc.player != null) {
                mc.setScreen(new JaseMenu());
            }
        }

        zooming = JaseConfig.zoom && mc.screen == null && zoomKey.isDown();

        fullbright(mc);
        Watchdog.tick(mc);
    }

    /** Fullbright = a client-side-only night vision effect that we keep topped up. */
    private static void fullbright(Minecraft mc) {
        if (mc.player == null) {
            nightVisionApplied = false;
            return;
        }
        if (JaseConfig.fullbright) {
            MobEffectInstance current = mc.player.getEffect(MobEffects.NIGHT_VISION);
            if (current == null || current.getDuration() < 400) {
                mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1000, 0, false, false, false));
            }
            nightVisionApplied = true;
        } else if (nightVisionApplied) {
            mc.player.removeEffect(MobEffects.NIGHT_VISION);
            nightVisionApplied = false;
        }
    }
}
