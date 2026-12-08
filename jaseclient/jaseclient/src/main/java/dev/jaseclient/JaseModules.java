package dev.jaseclient;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** The list of modules shown in the menu. Add a line here to add a toggle. */
public final class JaseModules {

    public static final String[] CATEGORIES = {"Render", "Detect", "HUD"};

    public record Slider(String label, float min, float max, String format,
                         Supplier<Float> get, Consumer<Float> set) { }

    public record Module(String category, String name, String desc,
                         BooleanSupplier get, Consumer<Boolean> set, Slider slider) { }

    private static Module m(String cat, String name, String desc, BooleanSupplier get, Consumer<Boolean> set) {
        return new Module(cat, name, desc, get, set, null);
    }

    public static final List<Module> ALL = List.of(
            // Render
            m("Render", "Storage ESP", "Boxes storage through walls",
                    () -> JaseConfig.storageEsp, v -> JaseConfig.storageEsp = v),
            m("Render", "ESP: All Storage", "Also outside sus chunks",
                    () -> JaseConfig.espAllStorage, v -> JaseConfig.espAllStorage = v),
            m("Render", "Fullbright", "See clearly in caves and at night",
                    () -> JaseConfig.fullbright, v -> JaseConfig.fullbright = v),
            new Module("Render", "Custom FOV", "Past vanilla's 110 limit",
                    () -> JaseConfig.customFovEnabled, v -> JaseConfig.customFovEnabled = v,
                    new Slider("FOV", JaseConfig.MIN_FOV, JaseConfig.MAX_FOV, "%.0f",
                            () -> JaseConfig.customFov, v -> JaseConfig.customFov = v)),
            new Module("Render", "Zoom", "Hold the zoom key",
                    () -> JaseConfig.zoom, v -> JaseConfig.zoom = v,
                    new Slider("Zoom", JaseConfig.MIN_ZOOM, JaseConfig.MAX_ZOOM, "%.1fx",
                            () -> JaseConfig.zoomFactor, v -> JaseConfig.zoomFactor = v)),

            // Detect
            m("Detect", "Sus Chunk Alerts", "Warns about chunks full of storage or spawners",
                    () -> JaseConfig.susAlerts, v -> JaseConfig.susAlerts = v),
            m("Detect", "Player Watchdog", "Warns about impossible movement",
                    () -> JaseConfig.watchdog, v -> JaseConfig.watchdog = v),

            // HUD
            m("HUD", "Info HUD", "Master switch for the on-screen info",
                    () -> JaseConfig.hudEnabled, v -> JaseConfig.hudEnabled = v),
            m("HUD", "FPS", "Frames per second",
                    () -> JaseConfig.hudFps, v -> JaseConfig.hudFps = v),
            m("HUD", "Coordinates", "Your X, Y and Z",
                    () -> JaseConfig.hudCoords, v -> JaseConfig.hudCoords = v),
            m("HUD", "Ping", "Your latency to the server",
                    () -> JaseConfig.hudPing, v -> JaseConfig.hudPing = v),
            m("HUD", "Direction", "Which way you are facing",
                    () -> JaseConfig.hudFacing, v -> JaseConfig.hudFacing = v)
    );

    private JaseModules() { }
}
