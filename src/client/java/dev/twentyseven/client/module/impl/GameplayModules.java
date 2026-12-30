package dev.twentyseven.client.module.impl;

import dev.twentyseven.client.module.ClientModule;
import dev.twentyseven.client.module.ModuleCategory;
import dev.twentyseven.client.module.ModuleSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Vec3d;

public final class GameplayModules {
    private GameplayModules() { }

    public static final class TriggerBot extends ClientModule {
        private final ModuleSetting range = addSetting(ModuleSetting.number("range", "Attack range", 3.2, 1.5, 6.0, 0.1));
        private final ModuleSetting cooldown = addSetting(ModuleSetting.number("cooldown", "Attack cooldown", 0.95, 0.2, 1.0, 0.05));
        public TriggerBot() {
            super("triggerbot", "Trigger Bot", "Attacks a living entity already under the crosshair when cooldown is ready.", ModuleCategory.COMBAT);
        }
        @Override public void tick(MinecraftClient c) {
            if (c.player == null || c.world == null || c.interactionManager == null) return;
            if (!(c.targetedEntity instanceof LivingEntity target) || target == c.player || !target.isAlive()) return;
            if (c.player.squaredDistanceTo(target) > range.numberValue() * range.numberValue() || c.player.getAttackCooldownProgress(0.5F) < cooldown.numberValue()) return;
            c.interactionManager.attackEntity(c.player, target);
            c.player.swingHand(Hand.MAIN_HAND);
        }
    }

    public static final class HitSelect extends ClientModule {
        private final ModuleSetting cooldown = addSetting(ModuleSetting.number("cooldown", "Release below cooldown", 0.95, 0.5, 1.0, 0.01));
        public HitSelect() {
            super("hit-select", "Hit Select", "Gates held manual attacks until the vanilla cooldown is almost ready.", ModuleCategory.COMBAT);
        }
        @Override public void tick(MinecraftClient c) {
            if (c.player == null || c.options == null || !c.options.attackKey.isPressed()) return;
            if (!(c.targetedEntity instanceof LivingEntity target) || target == c.player || !target.isAlive()) return;
            if (c.player.getAttackCooldownProgress(0.5F) < cooldown.numberValue()) c.options.attackKey.setPressed(false);
        }
    }

    public static final class AutoMace extends ClientModule {
        private final ModuleSetting fallDistance = addSetting(ModuleSetting.number("fall-distance", "Minimum fall distance", 2.0, 0.5, 8.0, 0.5));
        private final ModuleSetting range = addSetting(ModuleSetting.number("range", "Target range", 6, 2, 12, 1));
        private int previousSlot = -1;
        private boolean switched;
        public AutoMace() {
            super("auto-mace", "Auto Mace", "Selects a hotbar mace for a falling attack window, then restores the previous slot.", ModuleCategory.COMBAT);
        }
        @Override public void tick(MinecraftClient c) {
            if (c.player == null) return;
            boolean fallingAttack = c.player.fallDistance > fallDistance.numberValue()
                    && c.targetedEntity instanceof LivingEntity target && target.isAlive()
                    && c.player.squaredDistanceTo(target) <= range.numberValue() * range.numberValue();
            if (fallingAttack && !switched) {
                for (int slot = 0; slot < 9; slot++) {
                    if (c.player.getInventory().getStack(slot).isOf(Items.MACE)) {
                        previousSlot = c.player.getInventory().selectedSlot;
                        c.player.getInventory().selectedSlot = slot;
                        switched = true;
                        break;
                    }
                }
            } else if (!fallingAttack && switched) restore(c);
        }
        @Override protected void onDisable(MinecraftClient c) { restore(c); }
        private void restore(MinecraftClient c) {
            if (switched && c.player != null && previousSlot >= 0 && previousSlot < 9)
                c.player.getInventory().selectedSlot = previousSlot;
            previousSlot = -1; switched = false;
        }
    }

    public static final class Speed extends ClientModule {
        private final ModuleSetting multiplier = addSetting(ModuleSetting.number("multiplier", "Horizontal multiplier", 1.015, 1.0, 1.15, 0.005));
        public Speed() { super("speed", "Speed", "Small ground movement boost; server rules still apply.", ModuleCategory.MOVEMENT); }
        @Override public void tick(MinecraftClient c) {
            if (c.player == null || !c.player.isOnGround()) return;
            var input = c.player.input.playerInput;
            if (!input.forward() && !input.backward() && !input.left() && !input.right()) return;
            Vec3d v = c.player.getVelocity();
            double h = Math.sqrt(v.x * v.x + v.z * v.z);
            if (h > 0.01 && h < 0.42) c.player.setVelocity(v.x * multiplier.numberValue(), v.y, v.z * multiplier.numberValue());
        }
    }

    public static final class Strafe extends ClientModule {
        private final ModuleSetting multiplier = addSetting(ModuleSetting.number("multiplier", "Air multiplier", 1.006, 1.0, 1.08, 0.001));
        public Strafe() { super("strafe", "Strafe", "Preserves a little more horizontal momentum while airborne.", ModuleCategory.MOVEMENT); }
        @Override public void tick(MinecraftClient c) {
            if (c.player == null || c.player.isOnGround()) return;
            var input = c.player.input.playerInput;
            if (!input.forward() && !input.backward() && !input.left() && !input.right()) return;
            Vec3d v = c.player.getVelocity();
            double h = Math.sqrt(v.x * v.x + v.z * v.z);
            if (h > 0.03 && h < 0.65) c.player.setVelocity(v.x * multiplier.numberValue(), v.y, v.z * multiplier.numberValue());
        }
    }

    public static final class AutoJump extends ClientModule {
        private final ModuleSetting forwardOnly = addSetting(ModuleSetting.bool("forward-only", "Forward key only", false));
        public AutoJump() { super("auto-jump", "Auto Jump", "Jumps automatically while a movement key is held.", ModuleCategory.MOVEMENT); }
        @Override public void tick(MinecraftClient c) {
            if (c.player == null || !c.player.isOnGround()) return;
            var input = c.player.input.playerInput;
            if (forwardOnly.boolValue() ? input.forward() : (input.forward() || input.backward() || input.left() || input.right())) c.player.jump();
        }
    }

    public static final class AutoTool extends ClientModule {
        private final ModuleSetting requireBlock = addSetting(ModuleSetting.bool("enabled", "Enable auto tool switching", true));
        public AutoTool() { super("auto-tool", "Auto Tool", "Selects the fastest hotbar tool for the block under your crosshair.", ModuleCategory.PLAYER); }
        @Override public void tick(MinecraftClient c) {
            if (c.player == null || c.world == null || !(c.crosshairTarget instanceof BlockHitResult hit)) return;
            if (!requireBlock.boolValue()) return;
            var state = c.world.getBlockState(hit.getBlockPos());
            int best = c.player.getInventory().selectedSlot;
            float speed = 1.0F;
            for (int slot = 0; slot < 9; slot++) {
                float candidate = c.player.getInventory().getStack(slot).getMiningSpeedMultiplier(state);
                if (candidate > speed) { speed = candidate; best = slot; }
            }
            c.player.getInventory().selectedSlot = best;
        }
    }

    public static final class PlayerRadar extends ClientModule {
        private final ModuleSetting range = addSetting(ModuleSetting.number("range", "Radar range", 64, 8, 256, 8));
        public PlayerRadar() { super("player-radar", "Player Radar", "Shows nearby player names and distances in the HUD.", ModuleCategory.RENDER); }
        @Override public void tick(MinecraftClient c) { }
    }
}
