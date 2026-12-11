package dev.velz.hitboxes;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.fabricmc.loader.api.FabricLoader;

public final class HitboxConfig {
    /** Satu poin slider = 0,05 block ke setiap sisi (100 = +5 block per sisi). */
    public static final double BLOCKS_PER_POINT = 0.05D;

    public static boolean enabled = false;
    public static boolean showBox = true;
    public static boolean players = true;
    public static boolean mobs = true;
    public static boolean animals = true;
    public static int width = 20;
    public static int height = 20;

    private HitboxConfig() {}

    public static double extraWidth() { return width * BLOCKS_PER_POINT; }
    public static double extraHeight() { return height * BLOCKS_PER_POINT; }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("hitboxes.properties");
    }

    public static void load() {
        Path f = file();
        if (!Files.exists(f)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(f)) {
            p.load(in);
        } catch (IOException e) {
            return;
        }
        enabled = Boolean.parseBoolean(p.getProperty("enabled", "false"));
        showBox = Boolean.parseBoolean(p.getProperty("showBox", "true"));
        players = Boolean.parseBoolean(p.getProperty("players", "true"));
        mobs = Boolean.parseBoolean(p.getProperty("mobs", "true"));
        animals = Boolean.parseBoolean(p.getProperty("animals", "true"));
        width = clamp(p.getProperty("width", "20"));
        height = clamp(p.getProperty("height", "20"));
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("enabled", String.valueOf(enabled));
        p.setProperty("showBox", String.valueOf(showBox));
        p.setProperty("players", String.valueOf(players));
        p.setProperty("mobs", String.valueOf(mobs));
        p.setProperty("animals", String.valueOf(animals));
        p.setProperty("width", String.valueOf(width));
        p.setProperty("height", String.valueOf(height));
        try (OutputStream out = Files.newOutputStream(file())) {
            p.store(out, "Hitboxes config");
        } catch (IOException ignored) {
        }
    }

    private static int clamp(String s) {
        try {
            return Math.max(0, Math.min(100, Integer.parseInt(s.trim())));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
