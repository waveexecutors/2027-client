package dev.twentyseven.client.module;

import net.minecraft.client.MinecraftClient;
import java.util.ArrayList;
import java.util.List;

public abstract class ClientModule {
    private final String id;
    private final String name;
    private final String description;
    private final ModuleCategory category;
    private boolean enabled;
    private final List<ModuleSetting> settings = new ArrayList<>();

    protected ClientModule(String id, String name, String description, ModuleCategory category) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
    }

    public final String id() { return id; }
    public final String name() { return name; }
    public final String description() { return description; }
    public final ModuleCategory category() { return category; }
    public final boolean enabled() { return enabled; }
    protected final ModuleSetting addSetting(ModuleSetting setting) { settings.add(setting); return setting; }
    public final List<ModuleSetting> settings() { return List.copyOf(settings); }
    public final ModuleSetting setting(String id) {
        return settings.stream().filter(s -> s.id().equals(id)).findFirst().orElse(null);
    }

    public final void setEnabled(boolean next) {
        if (enabled == next) return;
        enabled = next;
        if (next) onEnable(MinecraftClient.getInstance());
        else onDisable(MinecraftClient.getInstance());
    }

    public final void toggle() { setEnabled(!enabled); }
    public void tick(MinecraftClient client) { }
    protected void onEnable(MinecraftClient client) { }
    protected void onDisable(MinecraftClient client) { }
}
