package dev.twentyseven.client.module;

import dev.twentyseven.client.module.impl.SprintModule;
import dev.twentyseven.client.module.impl.ZoomModule;
import dev.twentyseven.client.module.impl.GameplayModules;
import dev.twentyseven.client.module.impl.FinderModules;
import dev.twentyseven.client.module.impl.AdvancedModules;
import dev.twentyseven.client.module.impl.CombatModules;
import net.minecraft.client.MinecraftClient;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

public final class ModuleRegistry {
    private static final List<ClientModule> MODULES = new ArrayList<>();
    private static boolean registered;
    private ModuleRegistry() { }

    public static void registerDefaults() {
        if (registered) return;
        registered = true;
        register(new GameplayModules.TriggerBot());
        register(new AdvancedModules.FakeLag());
        register(new AdvancedModules.CrystalOptimizer());
        register(new CombatModules.AutoCrystal());
        register(new CombatModules.SilentAura());
        register(new CombatModules.AutoTotem());
        register(new CombatModules.TargetHud());
        register(new SprintModule());
        register(new GameplayModules.Speed());
        register(new GameplayModules.Strafe());
        register(new GameplayModules.AutoJump());
        register(new ZoomModule());
        register(new GameplayModules.PlayerRadar());
        register(new AdvancedModules.Xray());
        register(new GameplayModules.AutoTool());
        register(new FinderModules.BaseFinder());
        register(new FinderModules.ChunkFinder());
        register(new GameplayModules.HitSelect());
        register(new GameplayModules.AutoMace());
        loadSettings();
    }

    public static void register(ClientModule module) {
        if (MODULES.stream().anyMatch(m -> m.id().equals(module.id())))
            throw new IllegalArgumentException("Duplicate module id: " + module.id());
        MODULES.add(module);
    }
    public static List<ClientModule> all() { return Collections.unmodifiableList(MODULES); }
    public static List<ClientModule> in(ModuleCategory category) {
        return MODULES.stream().filter(m -> m.category() == category).toList();
    }
    public static ClientModule byId(String id) {
        return MODULES.stream().filter(m -> m.id().equals(id)).findFirst().orElse(null);
    }
    public static void tick(MinecraftClient client) {
        for (ClientModule module : MODULES) if (module.enabled()) module.tick(client);
    }
    private static Path configFile() {
        return MinecraftClient.getInstance().runDirectory.toPath().resolve("config").resolve("2027-client-modules.properties");
    }
    public static void loadSettings() {
        Properties p = new Properties();
        try {
            Path path = configFile();
            if (Files.isRegularFile(path)) try (InputStream in = Files.newInputStream(path)) { p.load(in); }
            for (ClientModule module : MODULES) {
                if (Boolean.parseBoolean(p.getProperty("module." + module.id(), "false"))) module.setEnabled(true);
                for (ModuleSetting setting : module.settings()) {
                    String raw = p.getProperty("setting." + module.id() + "." + setting.id());
                    if (raw != null) setting.setRaw(raw);
                }
            }
        } catch (IOException ignored) { }
    }
    public static void saveSettings() {
        Properties p = new Properties();
        for (ClientModule module : MODULES) {
            p.setProperty("module." + module.id(), Boolean.toString(module.enabled()));
            for (ModuleSetting setting : module.settings())
                p.setProperty("setting." + module.id() + "." + setting.id(), setting.rawValue());
        }
        try {
            Path path = configFile();
            Files.createDirectories(path.getParent());
            try (OutputStream out = Files.newOutputStream(path)) { p.store(out, "2027 Client module states"); }
        } catch (IOException ignored) { }
    }
}
