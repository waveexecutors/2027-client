package dev.twentyseven.client.module;

import net.minecraft.client.MinecraftClient;

public abstract class ClientModule {
    private final String id;
    private final String name;
    private final String description;
    private final ModuleCategory category;
    private boolean enabled;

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
