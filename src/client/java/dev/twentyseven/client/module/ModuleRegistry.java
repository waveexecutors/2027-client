package dev.twentyseven.client.module;

import dev.twentyseven.client.module.impl.SprintModule;
import dev.twentyseven.client.module.impl.ZoomModule;
import net.minecraft.client.MinecraftClient;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleRegistry {
    private static final List<ClientModule> MODULES = new ArrayList<>();
    private static boolean registered;

    private ModuleRegistry() { }

    public static void registerDefaults() {
        if (registered) return;
        registered = true;
        register(new SprintModule());
        register(new ZoomModule());
    }

    public static void register(ClientModule module) {
        if (MODULES.stream().anyMatch(existing -> existing.id().equals(module.id()))) {
            throw new IllegalArgumentException("Duplicate module id: " + module.id());
        }
        MODULES.add(module);
    }

    public static List<ClientModule> all() { return Collections.unmodifiableList(MODULES); }

    public static List<ClientModule> in(ModuleCategory category) {
        return MODULES.stream().filter(module -> module.category() == category).toList();
    }

    public static void tick(MinecraftClient client) {
        for (ClientModule module : MODULES) {
            if (module.enabled()) module.tick(client);
        }
    }
}
