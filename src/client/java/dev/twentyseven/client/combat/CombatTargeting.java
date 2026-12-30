package dev.twentyseven.client.combat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;

public final class CombatTargeting {
    private CombatTargeting() { }

    public static PlayerEntity closestPlayer(MinecraftClient client, double range) {
        if (client.player == null || client.world == null) return null;
        double maxSquared = range * range;
        return client.world.getPlayers().stream()
                .filter(p -> p != client.player && p.isAlive() && !p.isSpectator())
                .filter(p -> !p.isCreative())
                .filter(p -> client.player.squaredDistanceTo(p) <= maxSquared)
                .min((a, b) -> Double.compare(client.player.squaredDistanceTo(a), client.player.squaredDistanceTo(b)))
                .orElse(null);
    }
}
