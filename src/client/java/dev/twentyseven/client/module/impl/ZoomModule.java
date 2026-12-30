package dev.twentyseven.client.module.impl;

import dev.twentyseven.client.module.ClientModule;
import dev.twentyseven.client.module.ModuleCategory;
import net.minecraft.client.MinecraftClient;

public final class ZoomModule extends ClientModule {
    private Integer previousFov;
    private static final int ZOOM_FOV = 30;

    public ZoomModule() {
        super("zoom", "Zoom", "Temporarily narrows the field of view while enabled.", ModuleCategory.RENDER);
    }

    @Override
    protected void onEnable(MinecraftClient client) {
        if (client.options != null) {
            previousFov = client.options.getFov().getValue();
            client.options.getFov().setValue(ZOOM_FOV);
        }
    }

    @Override
    public void tick(MinecraftClient client) {
        if (client.options != null) client.options.getFov().setValue(ZOOM_FOV);
    }

    @Override
    protected void onDisable(MinecraftClient client) {
        if (client.options != null && previousFov != null) {
            client.options.getFov().setValue(previousFov);
        }
        previousFov = null;
    }
}
