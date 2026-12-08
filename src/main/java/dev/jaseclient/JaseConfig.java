package dev.jaseclient;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** All Jase Client settings. Saved to config/jaseclient.properties. */
public final class JaseConfig {
    public static final float MIN_FOV = 30f;
    public static final float MAX_FOV = 150f;
    public static final float MIN_ZOOM = 1.5f;
    public static final float MAX_ZOOM = 10f;

    // Render
    public static boolean storageEsp = true;
    public static boolean espAllStorage = false; // false = only storage inside sus chunks
    public static boolean fullbright = false;
    public static boolean customFovEnabled = false;
    public static float customFov = 90f;
    public static boolean zoom = true;
    public static float zoomFactor = 4f;

    // Detect
    public static boolean susAlerts = true;
    public static boolean watchdog = true;

    // HUD
    public static boolean hudEnabled = true;
    public static boolean hudFps = true;
    public static boolean hudCoords = true;
    public static boolean hudPing = false;
    public static boolean hudFacing = false;

    private JaseConfig() { }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("jaseclient.properties");
    }

    public static void load() {
        Path p = file();
        if (!Files.exists(p)) return;
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(p)) {
            props.load(in);
        } catch (IOException e) {
            return;
        }
        storageEsp = bool(props, "storageEsp", storageEsp);
        espAllStorage = bool(props, "espAllStorage", espAllStorage);
        fullbright = bool(props, "fullbright", fullbright);
        customFovEnabled = bool(props, "customFovEnabled", customFovEnabled);
        customFov = clamp(num(props, "customFov", customFov), MIN_FOV, MAX_FOV);
        zoom = bool(props, "zoom", zoom);
        zoomFactor = clamp(num(props, "zoomFactor", zoomFactor), MIN_ZOOM, MAX_ZOOM);
        susAlerts = bool(props, "susAlerts", susAlerts);
        watchdog = bool(props, "watchdog", watchdog);
        hudEnabled = bool(props, "hudEnabled", hudEnabled);
        hudFps = bool(props, "hudFps", hudFps);
        hudCoords = bool(props, "hudCoords", hudCoords);
        hudPing = bool(props, "hudPing", hudPing);
        hudFacing = bool(props, "hudFacing", hudFacing);
    }

    public static void save() {
        Properties props = new Properties();
        put(props, "storageEsp", storageEsp);
        put(props, "espAllStorage", espAllStorage);
        put(props, "fullbright", fullbright);
        put(props, "customFovEnabled", customFovEnabled);
        props.setProperty("customFov", String.valueOf(customFov));
        put(props, "zoom", zoom);
        props.setProperty("zoomFactor", String.valueOf(zoomFactor));
        put(props, "susAlerts", susAlerts);
        put(props, "watchdog", watchdog);
        put(props, "hudEnabled", hudEnabled);
        put(props, "hudFps", hudFps);
        put(props, "hudCoords", hudCoords);
        put(props, "hudPing", hudPing);
        put(props, "hudFacing", hudFacing);
        try (OutputStream out = Files.newOutputStream(file())) {
            props.store(out, "Jase Client settings");
        } catch (IOException ignored) { }
    }

    private static void put(Properties p, String key, boolean v) {
        p.setProperty(key, String.valueOf(v));
    }

    private static boolean bool(Properties p, String key, boolean def) {
        String v = p.getProperty(key);
        return v == null ? def : Boolean.parseBoolean(v);
    }

    private static float num(Properties p, String key, float def) {
        try {
            return Float.parseFloat(p.getProperty(key, String.valueOf(def)));
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }
}
