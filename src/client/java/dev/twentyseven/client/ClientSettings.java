package dev.twentyseven.client;

import net.minecraft.client.MinecraftClient;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ClientSettings {
    public static boolean uiSounds = true;
    public static boolean smoothAnimations = true;
    public static boolean rainbowAccent = false;
    public static boolean finderHud = true;

    private ClientSettings() { }

    private static Path file() {
        return MinecraftClient.getInstance().runDirectory.toPath().resolve("config").resolve("2027-client.properties");
    }

    public static void load() {
        Properties p = new Properties();
        try {
            Path path = file();
            if (Files.isRegularFile(path)) try (InputStream in = Files.newInputStream(path)) { p.load(in); }
            uiSounds = Boolean.parseBoolean(p.getProperty("uiSounds", "true"));
            smoothAnimations = Boolean.parseBoolean(p.getProperty("smoothAnimations", "true"));
            rainbowAccent = Boolean.parseBoolean(p.getProperty("rainbowAccent", "false"));
            finderHud = Boolean.parseBoolean(p.getProperty("finderHud", "true"));
        } catch (IOException ignored) { }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("uiSounds", Boolean.toString(uiSounds));
        p.setProperty("smoothAnimations", Boolean.toString(smoothAnimations));
        p.setProperty("rainbowAccent", Boolean.toString(rainbowAccent));
        p.setProperty("finderHud", Boolean.toString(finderHud));
        try {
            Path path = file();
            Files.createDirectories(path.getParent());
            try (OutputStream out = Files.newOutputStream(path)) { p.store(out, "2027 Client settings"); }
        } catch (IOException ignored) { }
    }
}
