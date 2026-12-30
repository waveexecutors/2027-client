package dev.twentyseven.client.module.impl;

import dev.twentyseven.client.module.ClientModule;
import dev.twentyseven.client.module.ModuleCategory;
import dev.twentyseven.client.module.ModuleRegistry;
import dev.twentyseven.client.module.ModuleSetting;
import dev.twentyseven.client.network.FakeLagManager;
import dev.twentyseven.client.render.XrayState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class AdvancedModules {
    private AdvancedModules() { }

    public static final class FakeLag extends ClientModule {
        private static int delayMillis = 320;
        private final ModuleSetting delay = addSetting(ModuleSetting.number("delay", "Packet delay (ms)", 320, 80, 900, 20));
        public FakeLag() {
            super("fake-lag", "FakeLag", "Delays local movement packets only; never holds keepalive or chat packets.", ModuleCategory.COMBAT);
        }
        public static int delayMillis() { return Math.max(80, Math.min(900, delayMillis)); }
        public static void setDelayMillis(int value) { delayMillis = Math.max(80, Math.min(900, value)); }
        @Override public void tick(MinecraftClient client) { delayMillis = (int) delay.numberValue(); FakeLagManager.tick(); }
        @Override protected void onDisable(MinecraftClient client) { FakeLagManager.flushAll(); }
    }

    public static final class CrystalOptimizer extends ClientModule {
        private static double selfWarningDistance = 4.0;
        private final ModuleSetting selfWarning = addSetting(ModuleSetting.number("self-warning", "Self-distance penalty", 4, 2, 8, 0.5));
        public CrystalOptimizer() {
            super("crystal-optimizer", "Crystal Optimizer", "Prioritizes safe crystal bases close to the target and away from your own position.", ModuleCategory.COMBAT);
        }
        @Override public void tick(MinecraftClient client) {
            selfWarningDistance = selfWarning.numberValue();
        }
        public static double score(MinecraftClient c, PlayerEntity target, BlockPos base) {
            double enemy = target.squaredDistanceTo(Vec3d.ofCenter(base.up()));
            double self = c.player == null ? 0 : c.player.squaredDistanceTo(Vec3d.ofCenter(base.up()));
            double safe = selfWarningDistance * selfWarningDistance;
            return enemy + (self < safe ? 1000.0 : 0.0) + (self < (safe + 9.0) ? 18.0 : 0.0);
        }
    }

    public static final class AutoCrystal extends ClientModule {
        private long lastAction;
        public AutoCrystal() {
            super("auto-crystal", "Auto Crystal", "Places and attacks nearby end crystals against the closest player target.", ModuleCategory.COMBAT);
        }

        @Override public void tick(MinecraftClient c) {
            if (c.player == null || c.world == null || c.interactionManager == null) return;
            long now = System.currentTimeMillis();
            if (now - lastAction < 180L) return;

            PlayerEntity target = c.world.getPlayers().stream()
                    .filter(p -> p != c.player && p.isAlive() && !p.isSpectator())
                    .filter(p -> c.player.squaredDistanceTo(p) <= 9.0 * 9.0)
                    .min((a, b) -> Double.compare(c.player.squaredDistanceTo(a), c.player.squaredDistanceTo(b)))
                    .orElse(null);
            if (target == null) return;

            for (EndCrystalEntity crystal : c.world.getEntitiesByClass(EndCrystalEntity.class,
                    target.getBoundingBox().expand(4.0), e -> true)) {
                double toTarget = crystal.squaredDistanceTo(target);
                double toSelf = crystal.squaredDistanceTo(c.player);
                if (toTarget <= 4.5 * 4.5 && toSelf >= 3.0 * 3.0) {
                    c.interactionManager.attackEntity(c.player, crystal);
                    c.player.swingHand(Hand.MAIN_HAND);
                    lastAction = now;
                    return;
                }
            }

            Hand hand = crystalHand(c);
            if (hand == null) return;
            BlockPos base = findBase(c, target);
            if (base == null) return;

            int previousSlot = c.player.getInventory().selectedSlot;
            if (hand == Hand.MAIN_HAND) {
                int slot = crystalSlot(c);
                if (slot < 0) return;
                c.player.getInventory().selectedSlot = slot;
            }
            BlockPos hitPos = base;
            Vec3d hitVec = new Vec3d(hitPos.getX() + 0.5, hitPos.getY() + 1.0, hitPos.getZ() + 0.5);
            c.interactionManager.interactBlock(c.player, hand,
                    new BlockHitResult(hitVec, Direction.UP, hitPos, false));
            c.player.swingHand(hand);
            if (hand == Hand.MAIN_HAND) c.player.getInventory().selectedSlot = previousSlot;
            lastAction = now;
        }

        private Hand crystalHand(MinecraftClient c) {
            if (c.player.getOffHandStack().isOf(Items.END_CRYSTAL)) return Hand.OFF_HAND;
            return crystalSlot(c) >= 0 ? Hand.MAIN_HAND : null;
        }
        private int crystalSlot(MinecraftClient c) {
            for (int slot = 0; slot < 9; slot++)
                if (c.player.getInventory().getStack(slot).isOf(Items.END_CRYSTAL)) return slot;
            return -1;
        }
        private BlockPos findBase(MinecraftClient c, PlayerEntity target) {
            BlockPos center = target.getBlockPos();
            BlockPos best = null;
            double bestScore = Double.MAX_VALUE;
            boolean optimized = ModuleRegistry.byId("crystal-optimizer") != null
                    && ModuleRegistry.byId("crystal-optimizer").enabled();
            for (int x = center.getX() - 3; x <= center.getX() + 3; x++) {
                for (int z = center.getZ() - 3; z <= center.getZ() + 3; z++) {
                    for (int y = center.getY() - 1; y <= center.getY() + 1; y++) {
                        BlockPos pos = new BlockPos(x, y, z);
                        if (!c.world.getBlockState(pos).isOf(Blocks.OBSIDIAN)
                                && !c.world.getBlockState(pos).isOf(Blocks.BEDROCK)) continue;
                        if (!c.world.getBlockState(pos.up()).isAir()
                                || !c.world.getBlockState(pos.up(2)).isAir()) continue;
                        if (c.player.squaredDistanceTo(Vec3d.ofCenter(pos.up())) < 3.0 * 3.0) continue;
                        boolean occupied = !c.world.getEntitiesByClass(EndCrystalEntity.class,
                                new Box(pos.up(), pos.up(3)), e -> true).isEmpty();
                        if (occupied) continue;
                        double score = optimized ? CrystalOptimizer.score(c, target, pos)
                                : target.squaredDistanceTo(Vec3d.ofCenter(pos.up()));
                        if (score < bestScore) { bestScore = score; best = pos; }
                    }
                }
            }
            return best;
        }
    }

    public static final class Xray extends ClientModule {
        public Xray() {
            super("xray", "X-Ray", "Hides non-ore block models so loaded ore blocks remain visible.", ModuleCategory.RENDER);
        }
        @Override protected void onEnable(MinecraftClient c) {
            XrayState.setEnabled(true);
            if (c.worldRenderer != null) c.worldRenderer.reload();
        }
        @Override protected void onDisable(MinecraftClient c) {
            XrayState.setEnabled(false);
            if (c.worldRenderer != null) c.worldRenderer.reload();
        }
    }
}
