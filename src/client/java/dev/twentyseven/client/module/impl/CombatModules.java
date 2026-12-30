package dev.twentyseven.client.module.impl;

import dev.twentyseven.client.combat.AimUtil;
import dev.twentyseven.client.combat.CombatTargeting;
import dev.twentyseven.client.module.ClientModule;
import dev.twentyseven.client.module.ModuleCategory;
import dev.twentyseven.client.module.ModuleRegistry;
import dev.twentyseven.client.module.ModuleSetting;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class CombatModules {
    private CombatModules() { }

    public static final class SilentAura extends ClientModule {
        private final ModuleSetting range = addSetting(ModuleSetting.number("range", "Target range", 4.2, 2.0, 6.0, 0.1));
        private final ModuleSetting delay = addSetting(ModuleSetting.number("delay", "Attack delay (ms)", 95, 0, 500, 5));
        private final ModuleSetting cooldown = addSetting(ModuleSetting.number("cooldown", "Minimum attack cooldown", 0.88, 0.1, 1.0, 0.02));
        private final ModuleSetting rotate = addSetting(ModuleSetting.bool("rotate", "3D silent rotation", true));
        private final ModuleSetting swordOnly = addSetting(ModuleSetting.bool("sword-only", "Sword in main hand only", true));
        private long lastAttack;

        public SilentAura() {
            super("silent-aura", "Silent Aura", "A sword-focused aura that aims the player model/server rotation without moving the camera.", ModuleCategory.COMBAT);
        }

        @Override public void tick(MinecraftClient c) {
            if (c.player == null || c.world == null || c.interactionManager == null) return;
            PlayerEntity target = CombatTargeting.closestPlayer(c, range.numberValue());
            if (target == null || c.player.squaredDistanceTo(target) > range.numberValue() * range.numberValue()) {
                AimUtil.resetVisual(c);
                return;
            }
            if (swordOnly.boolValue() && !(c.player.getMainHandStack().getItem() instanceof SwordItem)) {
                AimUtil.resetVisual(c);
                return;
            }
            if (!rotate.boolValue()) AimUtil.resetVisual(c);
            if (c.player.getAttackCooldownProgress(0.5F) < cooldown.numberValue()) return;
            long now = System.currentTimeMillis();
            if (now - lastAttack < delay.numberValue()) return;
            if (rotate.boolValue()) AimUtil.face(c, target.getPos().add(0, target.getHeight() * 0.55, 0));
            c.interactionManager.attackEntity(c.player, target);
            c.player.swingHand(Hand.MAIN_HAND);
            lastAttack = now;
        }
        @Override protected void onDisable(MinecraftClient c) { AimUtil.resetVisual(c); }
    }

    public static final class AutoTotem extends ClientModule {
        private final ModuleSetting mode = addSetting(ModuleSetting.mode("mode", "Swap condition", "Below health", "Always", "Below health"));
        private final ModuleSetting health = addSetting(ModuleSetting.number("health", "Health threshold", 12, 1, 20, 1));
        private final ModuleSetting delay = addSetting(ModuleSetting.number("delay", "Swap delay (ms)", 0, 0, 500, 10));
        private long lastSwap;

        public AutoTotem() {
            super("auto-totem", "Auto Totem", "Quickly swaps a totem into the offhand from the player inventory.", ModuleCategory.COMBAT);
        }

        @Override public void tick(MinecraftClient c) {
            if (c.player == null || c.interactionManager == null) return;
            if (c.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;
            if (mode.modeValue().equals("Below health") && c.player.getHealth() > health.numberValue()) return;
            long now = System.currentTimeMillis();
            if (now - lastSwap < delay.numberValue()) return;

            // SWAP button 40 means the offhand slot. Use the player's own inventory handler only.
            if (c.player.currentScreenHandler != c.player.playerScreenHandler) return;
            for (int slot = 9; slot <= 44 && slot < c.player.playerScreenHandler.slots.size(); slot++) {
                if (c.player.playerScreenHandler.getSlot(slot).getStack().isOf(Items.TOTEM_OF_UNDYING)) {
                    c.interactionManager.clickSlot(c.player.playerScreenHandler.syncId, slot, 40,
                            SlotActionType.SWAP, c.player);
                    lastSwap = now;
                    return;
                }
            }
        }
    }

    public static final class AutoCrystal extends ClientModule {
        private final ModuleSetting targetRange = addSetting(ModuleSetting.number("target-range", "Target range", 10, 3, 18, 1));
        private final ModuleSetting baseRange = addSetting(ModuleSetting.number("base-range", "Crystal base search range", 4, 1, 7, 1));
        private final ModuleSetting selfSafety = addSetting(ModuleSetting.number("self-safety", "Minimum self distance", 4.5, 2, 8, 0.5));
        private final ModuleSetting delay = addSetting(ModuleSetting.number("delay", "Action delay (ms)", 85, 0, 500, 5));
        private final ModuleSetting placeObsidian = addSetting(ModuleSetting.bool("place-obsidian", "Place obsidian bases", true));
        private final ModuleSetting rotate = addSetting(ModuleSetting.bool("rotate", "3D silent rotation", true));
        private long lastAction;

        private record Placement(BlockPos support, Direction face, Vec3d hit) { }

        public AutoCrystal() {
            super("auto-crystal", "Auto Crystal", "Places obsidian near a target, places crystals, then detonates them with silent player-model aiming.", ModuleCategory.COMBAT);
        }

        @Override public void tick(MinecraftClient c) {
            if (c.player == null || c.world == null || c.interactionManager == null) return;
            if (!rotate.boolValue()) AimUtil.resetVisual(c);
            long now = System.currentTimeMillis();
            if (now - lastAction < delay.numberValue()) return;
            PlayerEntity target = CombatTargeting.closestPlayer(c, targetRange.numberValue());
            if (target == null) { AimUtil.resetVisual(c); return; }

            EndCrystalEntity crystal = c.world.getEntitiesByClass(EndCrystalEntity.class,
                    target.getBoundingBox().expand(4.0), e -> e.isAlive()).stream()
                    .filter(e -> e.squaredDistanceTo(target) <= 5.5 * 5.5)
                    .filter(e -> e.squaredDistanceTo(c.player) >= selfSafety.numberValue() * selfSafety.numberValue())
                    .min((a, b) -> Double.compare(a.squaredDistanceTo(target), b.squaredDistanceTo(target)))
                    .orElse(null);
            if (crystal != null) {
                if (rotate.boolValue()) AimUtil.face(c, crystal.getPos());
                else AimUtil.resetVisual(c);
                c.interactionManager.attackEntity(c.player, crystal);
                c.player.swingHand(Hand.MAIN_HAND);
                lastAction = now;
                return;
            }

            BlockPos base = findBase(c, target);
            if (base != null) {
                Hand crystalHand = findHand(c, Items.END_CRYSTAL);
                if (crystalHand == null) return;
                Vec3d hit = new Vec3d(base.getX() + 0.5, base.getY() + 1.0, base.getZ() + 0.5);
                if (rotate.boolValue()) AimUtil.face(c, hit);
                else AimUtil.resetVisual(c);
                c.interactionManager.interactBlock(c.player, crystalHand,
                        new BlockHitResult(hit, Direction.UP, base, false));
                c.player.swingHand(crystalHand);
                lastAction = now;
                return;
            }

            if (!placeObsidian.boolValue()) return;
            Placement placement = findObsidianPlacement(c, target);
            if (placement == null) return;
            Hand obsidianHand = findHand(c, Items.OBSIDIAN);
            if (obsidianHand == null) return;
            if (rotate.boolValue()) AimUtil.face(c, placement.hit());
            else AimUtil.resetVisual(c);
            c.interactionManager.interactBlock(c.player, obsidianHand,
                    new BlockHitResult(placement.hit(), placement.face(), placement.support(), false));
            c.player.swingHand(obsidianHand);
            lastAction = now;
        }
        @Override protected void onDisable(MinecraftClient c) { AimUtil.resetVisual(c); }

        private BlockPos findBase(MinecraftClient c, PlayerEntity target) {
            BlockPos center = target.getBlockPos();
            BlockPos best = null;
            double score = Double.MAX_VALUE;
            int r = (int) baseRange.numberValue();
            boolean optimized = ModuleRegistry.byId("crystal-optimizer") != null
                    && ModuleRegistry.byId("crystal-optimizer").enabled();
            for (int x = center.getX() - r; x <= center.getX() + r; x++) {
                for (int z = center.getZ() - r; z <= center.getZ() + r; z++) {
                    for (int y = center.getY() - 2; y <= center.getY() + 1; y++) {
                        BlockPos pos = new BlockPos(x, y, z);
                        if (!c.world.getBlockState(pos).isOf(Blocks.OBSIDIAN)
                                && !c.world.getBlockState(pos).isOf(Blocks.BEDROCK)) continue;
                        if (!c.world.getBlockState(pos.up()).isAir()
                                || !c.world.getBlockState(pos.up(2)).isAir()) continue;
                        if (c.player.squaredDistanceTo(Vec3d.ofCenter(pos.up())) < selfSafety.numberValue() * selfSafety.numberValue()) continue;
                        if (!c.world.getEntitiesByClass(EndCrystalEntity.class, new Box(pos.up(), pos.up(3)), e -> e.isAlive()).isEmpty()) continue;
                        double next = optimized ? AdvancedModules.CrystalOptimizer.score(c, target, pos)
                                : target.squaredDistanceTo(Vec3d.ofCenter(pos.up()));
                        if (next < score) { score = next; best = pos; }
                    }
                }
            }
            return best;
        }

        private Placement findObsidianPlacement(MinecraftClient c, PlayerEntity target) {
            BlockPos center = target.getBlockPos();
            int r = (int) Math.ceil(baseRange.numberValue());
            Placement best = null;
            double bestScore = Double.MAX_VALUE;
            for (int y = center.getY() - 1; y <= center.getY(); y++) {
                for (int x = center.getX() - r; x <= center.getX() + r; x++) {
                    for (int z = center.getZ() - r; z <= center.getZ() + r; z++) {
                        BlockPos place = new BlockPos(x, y, z);
                        if (!c.world.getBlockState(place).isAir()
                                || !c.world.getBlockState(place.up()).isAir()
                                || !c.world.getBlockState(place.up(2)).isAir()) continue;
                        if (target.squaredDistanceTo(Vec3d.ofCenter(place.up())) > (r + 1.0) * (r + 1.0)) continue;
                        if (c.player.squaredDistanceTo(Vec3d.ofCenter(place.up())) < selfSafety.numberValue() * selfSafety.numberValue()) continue;
                        if (!c.world.getOtherEntities(c.player, new Box(place),
                                e -> e instanceof PlayerEntity || e instanceof EndCrystalEntity).isEmpty()) continue;

                        for (Direction offset : Direction.values()) {
                            BlockPos support = place.offset(offset);
                            if (!c.world.getBlockState(support).isSolidBlock(c.world, support)) continue;
                            Direction face = offset.getOpposite();
                            Vec3d hit = Vec3d.ofCenter(support).add(
                                    face.getOffsetX() * 0.5, face.getOffsetY() * 0.5, face.getOffsetZ() * 0.5);
                            double next = target.squaredDistanceTo(Vec3d.ofCenter(place.up()));
                            if (next < bestScore) {
                                bestScore = next;
                                best = new Placement(support, face, hit);
                            }
                            break;
                        }
                    }
                }
            }
            return best;
        }
        @Override protected void onDisable(MinecraftClient c) { AimUtil.resetVisual(c); }

        private Hand findHand(MinecraftClient c, net.minecraft.item.Item item) {
            if (c.player.getOffHandStack().isOf(item)) return Hand.OFF_HAND;
            int slot = findHotbarSlot(c, item);
            if (slot < 0) return null;
            int old = c.player.getInventory().selectedSlot;
            if (old != slot) {
                c.player.getInventory().selectedSlot = slot;
                c.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(slot));
            }
            return Hand.MAIN_HAND;
        }

        private int findHotbarSlot(MinecraftClient c, net.minecraft.item.Item item) {
            for (int i = 0; i < 9; i++) if (c.player.getInventory().getStack(i).isOf(item)) return i;
            return -1;
        }
    }

    public static final class TargetHud extends ClientModule {
        public TargetHud() {
            super("target-hud", "Target HUD", "Shows a modern animated target panel with skin face, health, armor and distance.", ModuleCategory.RENDER);
            addSetting(ModuleSetting.bool("face", "Show player face", true));
            addSetting(ModuleSetting.bool("armor", "Show armor value", true));
            addSetting(ModuleSetting.bool("distance", "Show target distance", true));
            addSetting(ModuleSetting.number("scale", "HUD scale", 1.0, 0.75, 1.5, 0.05));
        }
        @Override public void tick(MinecraftClient client) { }
    }
}
