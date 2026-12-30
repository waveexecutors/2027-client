package dev.twentyseven.client.module.impl;

import dev.twentyseven.client.module.ClientModule;
import dev.twentyseven.client.module.ModuleCategory;
import dev.twentyseven.client.module.ModuleSetting;
import net.minecraft.client.MinecraftClient;

public final class ZoomModule extends ClientModule {
    private Integer previousFov;
    private final ModuleSetting zoomFov = addSetting(ModuleSetting.number("fov", "Zoom field of view", 30, 10, 70, 2));

    public ZoomModule() {
        super("zoom", "Zoom", "Temporarily narrows the field of view while enabled.", ModuleCategory.RENDER);
    }

    @Override
    protected void onEnable(MinecraftClient client) {
        if (client.options != null) {
            previousFov = client.options.getFov().getValue();
            client.options.getFov().setValue((int) zoomFov.numberValue());
        }
    }

    @Override
    public void tick(MinecraftClient client) {
        if (client.options != null) client.options.getFov().setValue((int) zoomFov.numberValue());
    }

    @Override
    protected void onDisable(MinecraftClient client) {
        if (client.options != null && previousFov != null) {
            client.options.getFov().setValue(previousFov);
        }
        previousFov = null;
    }
}
