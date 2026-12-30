package dev.twentyseven.client.network;

import dev.twentyseven.client.module.ModuleRegistry;
import dev.twentyseven.client.module.impl.AdvancedModules;
import io.netty.channel.ChannelFutureListener;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

import java.util.concurrent.ConcurrentLinkedDeque;

public final class FakeLagManager {
    private record Delayed(ClientConnection connection, Packet<?> packet,
                           ChannelFutureListener listener, boolean flush, long releaseAt) { }

    private static final ConcurrentLinkedDeque<Delayed> QUEUE = new ConcurrentLinkedDeque<>();
    private static final ThreadLocal<Boolean> BYPASS = ThreadLocal.withInitial(() -> false);

    private FakeLagManager() { }

    public static boolean isBypassing() { return BYPASS.get(); }

    public static boolean intercept(ClientConnection connection, Packet<?> packet,
                                     ChannelFutureListener listener, boolean flush) {
        if (BYPASS.get() || !(packet instanceof PlayerMoveC2SPacket)) return false;
        var module = ModuleRegistry.byId("fake-lag");
        if (module == null || !module.enabled()) return false;

        long release = System.currentTimeMillis() + AdvancedModules.FakeLag.delayMillis();
        QUEUE.addLast(new Delayed(connection, packet, listener, flush, release));
        while (QUEUE.size() > 48) send(QUEUE.pollFirst());
        return true;
    }

    public static void tick() {
        long now = System.currentTimeMillis();
        while (true) {
            Delayed next = QUEUE.peekFirst();
            if (next == null || next.releaseAt() > now) break;
            send(QUEUE.pollFirst());
        }
    }

    public static void flushAll() {
        Delayed next;
        while ((next = QUEUE.pollFirst()) != null) send(next);
    }

    private static void send(Delayed item) {
        if (item == null) return;
        try {
            BYPASS.set(true);
            item.connection().send(item.packet(), item.listener(), item.flush());
        } finally {
            BYPASS.set(false);
        }
    }

    public static int queuedPackets() { return QUEUE.size(); }
}
