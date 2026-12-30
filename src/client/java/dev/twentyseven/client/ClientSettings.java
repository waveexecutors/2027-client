package dev.twentyseven.client;

import net.minecraft.client.MinecraftClient;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ClientSettings {
    public record VisualOption(String id, String label, boolean defaultEnabled) { }

    public static boolean uiSounds = true;
    public static boolean smoothAnimations = true;
    public static boolean rainbowAccent = false;
    public static boolean finderHud = true;

    private static final List<VisualOption> VISUAL_OPTIONS = List.of(
            new VisualOption("target-hud", "Animated Target HUD", true),
            new VisualOption("watermark", "2027 Watermark", true),
            new VisualOption("module-list", "Active Module List", true),
            new VisualOption("coordinates", "Coordinates HUD", false),
            new VisualOption("fps", "FPS Counter", true),
            new VisualOption("ping", "Network Ping", false),
            new VisualOption("keystrokes", "Keystrokes Panel", false),
            new VisualOption("armor", "Armor Status", true),
            new VisualOption("durability", "Held Item Durability", false),
            new VisualOption("clock", "Local Clock", false),
            new VisualOption("direction", "Direction Indicator", false),
            new VisualOption("speed", "Speedometer", false),
            new VisualOption("effects", "Potion Effect Count", false),
            new VisualOption("hunger", "Hunger Display", false),
            new VisualOption("held-item", "Held Item Label", false),
            new VisualOption("totems", "Totem Counter", false),
            new VisualOption("crystals", "Crystal Counter", false),
            new VisualOption("obsidian", "Obsidian Counter", false),
            new VisualOption("players", "Nearby Player Count", false),
            new VisualOption("chunk", "Chunk Coordinates", false),
            new VisualOption("rotation", "View Rotation", false),
            new VisualOption("health", "Health + Absorption", false),
            new VisualOption("target-distance", "Target Distance", false),
            new VisualOption("target-armor", "Target Armor", false),
            new VisualOption("velocity", "Velocity Monitor", false)
    );
    private static final Map<String, Boolean> VISUAL_ENABLED = new LinkedHashMap<>();

    static {
        for (VisualOption option : VISUAL_OPTIONS) VISUAL_ENABLED.put(option.id(), option.defaultEnabled());
    }

    private ClientSettings() { }

    public static List<VisualOption> visualOptions() { return VISUAL_OPTIONS; }
    public static boolean visualEnabled(String id) { return VISUAL_ENABLED.getOrDefault(id, false); }
    public static void toggleVisual(String id) {
        if (VISUAL_ENABLED.containsKey(id)) VISUAL_ENABLED.put(id, !VISUAL_ENABLED.get(id));
    }

    private static Path file() {
        return MinecraftClient.getInstance().runDirectory.toPath().resolve("config").resolve("2027-client.properties");
    }

    public static void load() {
        PropertiesCompat p = new PropertiesCompat();
        try {
            Path path = file();
            if (Files.isRegularFile(path)) try (InputStream in = Files.newInputStream(path)) { p.load(in); }
            uiSounds = p.bool("uiSounds", true);
            smoothAnimations = p.bool("smoothAnimations", true);
            rainbowAccent = p.bool("rainbowAccent", false);
            finderHud = p.bool("finderHud", true);
            for (VisualOption option : VISUAL_OPTIONS)
                VISUAL_ENABLED.put(option.id(), p.bool("visual." + option.id(), option.defaultEnabled()));
        } catch (IOException ignored) { }
    }

    public static void save() {
        java.util.Properties p = new java.util.Properties();
        p.setProperty("uiSounds", Boolean.toString(uiSounds));
        p.setProperty("smoothAnimations", Boolean.toString(smoothAnimations));
        p.setProperty("rainbowAccent", Boolean.toString(rainbowAccent));
        p.setProperty("finderHud", Boolean.toString(finderHud));
        VISUAL_ENABLED.forEach((id, enabled) -> p.setProperty("visual." + id, Boolean.toString(enabled)));
        try {
            Path path = file();
            Files.createDirectories(path.getParent());
            try (OutputStream out = Files.newOutputStream(path)) { p.store(out, "2027 Client settings"); }
        } catch (IOException ignored) { }
    }

    private static final class PropertiesCompat {
        private final java.util.Properties values = new java.util.Properties();
        void load(InputStream in) throws IOException { values.load(in); }
        boolean bool(String key, boolean fallback) { return Boolean.parseBoolean(values.getProperty(key, Boolean.toString(fallback))); }
    }
}
