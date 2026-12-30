package dev.twentyseven.client.module.impl;

import dev.twentyseven.client.module.ClientModule;
import dev.twentyseven.client.module.ModuleCategory;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Vec3d;

public final class GameplayModules {
    private GameplayModules() { }

    public static final class TriggerBot extends ClientModule {
        public TriggerBot() {
            super("triggerbot", "Trigger Bot", "Attacks a living entity already under the crosshair when cooldown is ready.", ModuleCategory.COMBAT);
        }
        @Override public void tick(MinecraftClient c) {
            if (c.player == null || c.world == null || c.interactionManager == null) return;
            if (!(c.targetedEntity instanceof LivingEntity target) || target == c.player || !target.isAlive()) return;
            if (c.player.squaredDistanceTo(target) > 3.2 * 3.2 || c.player.getAttackCooldownProgress(0.5F) < 1.0F) return;
            c.interactionManager.attackEntity(c.player, target);
            c.player.swingHand(Hand.MAIN_HAND);
        }
    }

    public static final class HitSelect extends ClientModule {
        public HitSelect() {
            super("hit-select", "Hit Select", "Gates held manual attacks until the vanilla cooldown is almost ready.", ModuleCategory.COMBAT);
        }
        @Override public void tick(MinecraftClient c) {
            if (c.player == null || c.options == null || !c.options.attackKey.isPressed()) return;
            if (!(c.targetedEntity instanceof LivingEntity target) || target == c.player || !target.isAlive()) return;
            if (c.player.getAttackCooldownProgress(0.5F) < 0.95F) c.options.attackKey.setPressed(false);
        }
    }

    public static final class AutoMace extends ClientModule {
        private int previousSlot = -1;
        private boolean switched;
        public AutoMace() {
            super("auto-mace", "Auto Mace", "Selects a hotbar mace for a falling attack window, then restores the previous slot.", ModuleCategory.COMBAT);
        }
        @Override public void tick(MinecraftClient c) {
            if (c.player == null) return;
            boolean fallingAttack = c.player.fallDistance > 2.0F
                    && c.targetedEntity instanceof LivingEntity target && target.isAlive()
                    && c.player.squaredDistanceTo(target) <= 36.0;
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
        public Speed() { super("speed", "Speed", "Small ground movement boost; server rules still apply.", ModuleCategory.MOVEMENT); }
        @Override public void tick(MinecraftClient c) {
            if (c.player == null || !c.player.isOnGround()) return;
            var input = c.player.input.playerInput;
            if (!input.forward() && !input.backward() && !input.left() && !input.right()) return;
            Vec3d v = c.player.getVelocity();
            double h = Math.sqrt(v.x * v.x + v.z * v.z);
            if (h > 0.01 && h < 0.42) c.player.setVelocity(v.x * 1.015, v.y, v.z * 1.015);
        }
    }

    public static final class Strafe extends ClientModule {
        public Strafe() { super("strafe", "Strafe", "Preserves a little more horizontal momentum while airborne.", ModuleCategory.MOVEMENT); }
        @Override public void tick(MinecraftClient c) {
            if (c.player == null || c.player.isOnGround()) return;
            var input = c.player.input.playerInput;
            if (!input.forward() && !input.backward() && !input.left() && !input.right()) return;
            Vec3d v = c.player.getVelocity();
            double h = Math.sqrt(v.x * v.x + v.z * v.z);
            if (h > 0.03 && h < 0.65) c.player.setVelocity(v.x * 1.006, v.y, v.z * 1.006);
        }
    }

    public static final class AutoJump extends ClientModule {
        public AutoJump() { super("auto-jump", "Auto Jump", "Jumps automatically while a movement key is held.", ModuleCategory.MOVEMENT); }
        @Override public void tick(MinecraftClient c) {
            if (c.player == null || !c.player.isOnGround()) return;
            var input = c.player.input.playerInput;
            if (input.forward() || input.backward() || input.left() || input.right()) c.player.jump();
        }
    }

    public static final class AutoTool extends ClientModule {
        public AutoTool() { super("auto-tool", "Auto Tool", "Selects the fastest hotbar tool for the block under your crosshair.", ModuleCategory.PLAYER); }
        @Override public void tick(MinecraftClient c) {
            if (c.player == null || c.world == null || !(c.crosshairTarget instanceof BlockHitResult hit)) return;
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
        public PlayerRadar() { super("player-radar", "Player Radar", "Shows nearby player names and distances in the HUD.", ModuleCategory.RENDER); }
        @Override public void tick(MinecraftClient c) { }
    }
}
