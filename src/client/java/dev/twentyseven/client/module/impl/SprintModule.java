package dev.twentyseven.client.module.impl;

import dev.twentyseven.client.module.ClientModule;
import dev.twentyseven.client.module.ModuleCategory;
import net.minecraft.client.MinecraftClient;

public final class SprintModule extends ClientModule {
    public SprintModule() {
        super("sprint", "Sprint", "Keeps sprint active while moving forward and not sneaking.", ModuleCategory.MOVEMENT);
    }

    @Override
    public void tick(MinecraftClient client) {
        if (client.player == null || client.player.isSneaking()) return;
        if (client.player.input.playerInput.forward() && !client.player.input.playerInput.backward()) {
            client.player.setSprinting(true);
        }
    }
}
