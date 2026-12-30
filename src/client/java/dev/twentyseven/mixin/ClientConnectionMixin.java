package dev.twentyseven.mixin;

import dev.twentyseven.client.network.FakeLagManager;
import io.netty.channel.ChannelFutureListener;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientConnection.class)
public abstract class ClientConnectionMixin {
    @Inject(method = "send(Lnet/minecraft/network/packet/Packet;Lio/netty/channel/ChannelFutureListener;Z)V",
            at = @At("HEAD"), cancellable = true)
    private void twentyseven$delayMovement(Packet<?> packet, ChannelFutureListener listener,
                                           boolean flush, CallbackInfo ci) {
        if (FakeLagManager.intercept((ClientConnection) (Object) this, packet, listener, flush)) {
            ci.cancel();
        }
    }
}
