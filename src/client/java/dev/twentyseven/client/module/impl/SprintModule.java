package dev.twentyseven.client.module.impl;

import dev.twentyseven.client.module.ClientModule;
import dev.twentyseven.client.module.ModuleCategory;
import dev.twentyseven.client.module.ModuleSetting;
import net.minecraft.client.MinecraftClient;

public final class SprintModule extends ClientModule {
    private final ModuleSetting omni = addSetting(ModuleSetting.bool("omni", "Sprint in all directions", false));
    private final ModuleSetting whileSneaking = addSetting(ModuleSetting.bool("sneak", "Allow sprint while sneaking", false));
    public SprintModule() {
        super("sprint", "Sprint", "Keeps sprint active while moving forward and not sneaking.", ModuleCategory.MOVEMENT);
    }

    @Override
    public void tick(MinecraftClient client) {
        if (client.player == null || (client.player.isSneaking() && !whileSneaking.boolValue())) return;
        var input = client.player.input.playerInput;
        boolean moving = omni.boolValue()
                ? (input.forward() || input.backward() || input.left() || input.right())
                : (input.forward() && !input.backward());
        if (moving) {
            client.player.setSprinting(true);
        }
    }
}
