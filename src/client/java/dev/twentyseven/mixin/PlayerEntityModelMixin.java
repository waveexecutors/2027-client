package dev.twentyseven.mixin;

import dev.twentyseven.client.combat.AimUtil;
import dev.twentyseven.client.emote.EmoteManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityModel.class)
public abstract class PlayerEntityModelMixin {
    @Inject(method = "setAngles", at = @At("TAIL"))
    private void twentyseven$animateLocalPlayer(PlayerEntityRenderState state, CallbackInfo ci) {
        if (state.playerName == null) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getSession() == null) return;
        if (!state.playerName.getString().equalsIgnoreCase(client.getSession().getUsername())) return;

        PlayerEntityModel model = (PlayerEntityModel) (Object) this;
        if (EmoteManager.isActive()) EmoteManager.applyPose(model, state.age);
        else AimUtil.applyRenderPitch(model);
    }
}
