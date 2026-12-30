package dev.twentyseven.client.combat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class AimUtil {
    private static float renderPitch;
    private static boolean active;

    private AimUtil() { }

    public static void face(MinecraftClient client, Vec3d target) {
        if (client.player == null || client.player.networkHandler == null) return;
        Vec3d eye = client.player.getEyePos();
        Vec3d delta = target.subtract(eye);
        double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        float yaw = MathHelper.wrapDegrees((float) (Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0));
        float pitch = MathHelper.clamp((float) -Math.toDegrees(Math.atan2(delta.y, horizontal)), -90.0F, 90.0F);

        renderPitch = pitch * 0.017453292F;
        active = true;
        client.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(
                yaw, pitch, client.player.isOnGround(), false));
        client.player.setBodyYaw(yaw);
        client.player.setHeadYaw(yaw);
    }

    public static void resetVisual(MinecraftClient client) {
        active = false;
        if (client.player == null) return;
        client.player.setBodyYaw(client.player.getYaw());
        client.player.setHeadYaw(client.player.getYaw());
    }

    public static void applyRenderPitch(PlayerEntityModel model) {
        if (active) model.head.pitch = renderPitch;
    }
}
