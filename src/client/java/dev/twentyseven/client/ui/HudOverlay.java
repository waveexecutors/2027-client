package dev.twentyseven.client.ui;

import dev.twentyseven.client.ClientSettings;
import dev.twentyseven.client.TwentySevenClient;
import dev.twentyseven.client.combat.CombatTargeting;
import dev.twentyseven.client.emote.EmoteManager;
import dev.twentyseven.client.module.ClientModule;
import dev.twentyseven.client.module.ModuleRegistry;
import dev.twentyseven.client.module.ModuleSetting;
import dev.twentyseven.client.module.impl.FinderModules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class HudOverlay {
    private static float animatedHealth = -1.0F;
    private HudOverlay() { }

    public static void register() {
        net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry.addLast(
                Identifier.of(TwentySevenClient.MOD_ID, "client_overlay"), (graphics, delta) -> {
            MinecraftClient c = MinecraftClient.getInstance();
            if (c.player == null || c.world == null) return;
            int y = 8;

            if (ClientSettings.visualEnabled("watermark")) {
                panel(graphics, 7, 7, 132, 25, 0xB90A101B);
                ClientFont.draw(graphics, "2027 CLIENT", 15, 15, 0xFF72DDF4);
                ClientFont.draw(graphics, "1.21.11", 91, 15, 0xFF9BAEC2);
                y = 38;
            }

            if (ClientSettings.visualEnabled("fps")) {
                y = line(graphics, "FPS  " + c.getCurrentFps(), 8, y, 0xFFE5EDF6);
            }
            if (ClientSettings.visualEnabled("ping")) {
                int ping = c.getNetworkHandler() == null ? -1
                        : c.getNetworkHandler().getPlayerListEntry(c.player.getUuid()) == null ? -1
                        : c.getNetworkHandler().getPlayerListEntry(c.player.getUuid()).getLatency();
                y = line(graphics, "PING  " + (ping < 0 ? "--" : ping + " ms"), 8, y, 0xFFE5EDF6);
            }
            if (ClientSettings.visualEnabled("coordinates")) {
                BlockPos p = c.player.getBlockPos();
                y = line(graphics, "XYZ  " + p.getX() + "  " + p.getY() + "  " + p.getZ(), 8, y, 0xFFE5EDF6);
            }
            if (ClientSettings.visualEnabled("chunk")) {
                y = line(graphics, "CHUNK  " + (c.player.getBlockX() >> 4) + "  " + (c.player.getBlockZ() >> 4), 8, y, 0xFFE5EDF6);
            }
            if (ClientSettings.visualEnabled("clock")) {
                y = line(graphics, "TIME  " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")), 8, y, 0xFFE5EDF6);
            }
            if (ClientSettings.visualEnabled("direction")) {
                y = line(graphics, "FACING  " + c.player.getHorizontalFacing().name(), 8, y, 0xFFE5EDF6);
            }
            if (ClientSettings.visualEnabled("rotation")) {
                y = line(graphics, "ROT  " + Math.round(c.player.getYaw()) + "° / " + Math.round(c.player.getPitch()) + "°", 8, y, 0xFFE5EDF6);
            }
            if (ClientSettings.visualEnabled("speed")) {
                double speed = Math.sqrt(c.player.getVelocity().x * c.player.getVelocity().x
                        + c.player.getVelocity().z * c.player.getVelocity().z) * 20.0;
                y = line(graphics, String.format(java.util.Locale.ROOT, "SPEED  %.1f m/s", speed), 8, y, 0xFFE5EDF6);
            }
            if (ClientSettings.visualEnabled("health")) {
                y = line(graphics, "HP  " + Math.round(c.player.getHealth()) + " + " + Math.round(c.player.getAbsorptionAmount()), 8, y, 0xFFFF9C9C);
            }
            if (ClientSettings.visualEnabled("hunger")) {
                y = line(graphics, "FOOD  " + c.player.getHungerManager().getFoodLevel() + "/20", 8, y, 0xFFFFC978);
            }
            if (ClientSettings.visualEnabled("effects")) {
                y = line(graphics, "EFFECTS  " + c.player.getStatusEffects().size(), 8, y, 0xFFB9A6FF);
            }
            if (ClientSettings.visualEnabled("players")) {
                y = line(graphics, "PLAYERS  " + Math.max(0, c.world.getPlayers().size() - 1), 8, y, 0xFF9DE5C2);
            }
            if (ClientSettings.visualEnabled("velocity")) {
                var v = c.player.getVelocity();
                y = line(graphics, String.format(java.util.Locale.ROOT, "VEL  %.2f / %.2f / %.2f", v.x, v.y, v.z), 8, y, 0xFF9DE5C2);
            }
            if (ClientSettings.visualEnabled("keystrokes")) {
                panel(graphics, 7, y, 92, 39, 0xB90A101B);
                drawKey(graphics, "W", 39, y + 3, c.options.forwardKey.isPressed());
                drawKey(graphics, "A", 19, y + 18, c.options.leftKey.isPressed());
                drawKey(graphics, "S", 39, y + 18, c.options.backKey.isPressed());
                drawKey(graphics, "D", 59, y + 18, c.options.rightKey.isPressed());
                y += 45;
            }
            if (ClientSettings.visualEnabled("armor")) {
                y = line(graphics, "ARMOR  " + c.player.getArmor() + "/20", 8, y, 0xFF94C9F5);
            }
            if (ClientSettings.visualEnabled("durability")) {
                var stack = c.player.getMainHandStack();
                if (stack.isEmpty() || stack.getMaxDamage() <= 0) y = line(graphics, "DURABILITY  --", 8, y, 0xFFCDD8E5);
                else y = line(graphics, "DURABILITY  " + (stack.getMaxDamage() - stack.getDamage()) + "/" + stack.getMaxDamage(), 8, y, 0xFFCDD8E5);
            }
            if (ClientSettings.visualEnabled("held-item")) {
                y = line(graphics, "HELD  " + c.player.getMainHandStack().getName().getString(), 8, y, 0xFFE5EDF6);
            }
            if (ClientSettings.visualEnabled("totems")) {
                y = line(graphics, "TOTEMS  " + count(c.player, Items.TOTEM_OF_UNDYING), 8, y, 0xFFFFD87C);
            }
            if (ClientSettings.visualEnabled("crystals")) {
                y = line(graphics, "CRYSTALS  " + count(c.player, Items.END_CRYSTAL), 8, y, 0xFFC9A6FF);
            }
            if (ClientSettings.visualEnabled("obsidian")) {
                y = line(graphics, "OBSIDIAN  " + count(c.player, Items.OBSIDIAN), 8, y, 0xFFB8C7DC);
            }

            var radar = ModuleRegistry.byId("player-radar");
            if (radar != null && radar.enabled()) {
                ModuleSetting range = radar.setting("range");
                double max = range == null ? 64.0 : range.numberValue();
                panel(graphics, 6, y, 184, 43, 0x990A101B);
                ClientFont.draw(graphics, "PLAYER RADAR", 11, y, 0xFF72DDF4);
                y += 12;
                int shown = 0;
                for (var player : c.world.getPlayers()) {
                    if (player == c.player || shown >= 3 || c.player.squaredDistanceTo(player) > max * max) continue;
                    long dist = Math.round(Math.sqrt(c.player.squaredDistanceTo(player)));
                    ClientFont.draw(graphics, player.getName().getString() + "  " + dist + "m", 11, y, 0xFFE6EDF7);
                    y += 10;
                    shown++;
                }
                y += 5;
            }

            if (ClientSettings.visualEnabled("module-list")) {
                List<ClientModule> active = ModuleRegistry.all().stream().filter(ClientModule::enabled)
                        .sorted((a, b) -> Integer.compare(b.name().length(), a.name().length())).toList();
                int right = c.getWindow().getScaledWidth() - 8;
                int listY = 8;
                for (ClientModule module : active) {
                    String label = module.name();
                    int w = c.textRenderer.getWidth(label) + 16;
                    panel(graphics, right - w, listY - 2, w, 17, 0x990A101B);
                    ClientFont.draw(graphics, label, right - w + 8, listY + 2, 0xFF72DDF4);
                    listY += 19;
                }
            }

            if (ClientSettings.finderHud) {
                var base = ModuleRegistry.byId("base-finder");
                if (base instanceof FinderModules.BaseFinder finder && base.enabled())
                    y = drawFindings(graphics, "BASE FINDER", finder.findings(), c, y, 0xFF72DDF4);
                var chunk = ModuleRegistry.byId("chunk-finder");
                if (chunk instanceof FinderModules.ChunkFinder finder && chunk.enabled())
                    y = drawFindings(graphics, "CHUNK FINDER", finder.findings(), c, y, 0xFF9BE38C);
            }

            if (!EmoteManager.activeName().isEmpty()) {
                panel(graphics, 7, c.getWindow().getScaledHeight() - 30, 180, 22, 0xB90A101B);
                ClientFont.draw(graphics, "EMOTE  " + EmoteManager.activeName(), 14,
                        c.getWindow().getScaledHeight() - 23, 0xFF8FE8F8);
            }

            ClientModule targetMod = ModuleRegistry.byId("target-hud");
            ClientModule aura = ModuleRegistry.byId("silent-aura");
            ClientModule crystal = ModuleRegistry.byId("auto-crystal");
            boolean targetHudEnabled = targetMod != null && targetMod.enabled();
            boolean combatTargeting = (aura != null && aura.enabled()) || (crystal != null && crystal.enabled());
            if (ClientSettings.visualEnabled("target-hud") && (targetHudEnabled || combatTargeting)) {
                PlayerEntity target = CombatTargeting.closestPlayer(c, 18.0);
                if (target != null) drawTargetHud(graphics, target, targetMod, c);
            }
        });
    }

    private static void drawTargetHud(DrawContext g, PlayerEntity target, ClientModule module, MinecraftClient c) {
        boolean showFace = settingBool(module, "face", true);
        boolean showArmor = settingBool(module, "armor", true) && ClientSettings.visualEnabled("target-armor");
        boolean showDistance = settingBool(module, "distance", true) && ClientSettings.visualEnabled("target-distance");
        double scale = settingNumber(module, "scale", 1.0);
        int w = Math.max(176, (int) (224 * scale));
        int h = Math.max(64, (int) (76 * scale));
        int x = c.getWindow().getScaledWidth() - w - 12;
        int y = c.getWindow().getScaledHeight() - h - 12;

        float hp = Math.max(0.0F, Math.min(target.getMaxHealth(), target.getHealth()));
        if (animatedHealth < 0) animatedHealth = hp;
        animatedHealth += (hp - animatedHealth) * 0.18F;
        float ratio = target.getMaxHealth() <= 0 ? 0 : animatedHealth / target.getMaxHealth();
        ratio = Math.max(0, Math.min(1, ratio));

        panel(g, x, y, w, h, 0xE9101722);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, 0xFF72DDF4);
        int textX = x + 12;
        if (showFace) {
            int faceX = x + 11, faceY = y + 11, faceSize = (int) (34 * scale);
            panel(g, faceX - 2, faceY - 2, faceSize + 4, faceSize + 4, 0xFF26384A);
            if (target instanceof AbstractClientPlayerEntity player) {
                Identifier skin = player.getSkin().body().texturePath();
                g.drawTexture(RenderPipelines.GUI_TEXTURED, skin, faceX, faceY, 8.0F, 8.0F,
                        faceSize, faceSize, 64, 64);
                g.drawTexture(RenderPipelines.GUI_TEXTURED, skin, faceX, faceY, 40.0F, 8.0F,
                        faceSize, faceSize, 64, 64);
            } else {
                g.fill(faceX, faceY, faceX + faceSize, faceY + faceSize, 0xFF526477);
            }
            textX = faceX + faceSize + 10;
        }
        ClientFont.draw(g, target.getName().getString(), textX, y + 10, 0xFFF1F6FC);
        ClientFont.draw(g, "PLAYER", textX, y + 26, 0xFF91A6BC);
        int right = x + w - 12;
        String health = String.format(java.util.Locale.ROOT, "%.1f HP", target.getHealth());
        int healthW = c.textRenderer.getWidth(health);
        ClientFont.draw(g, health, right - healthW, y + 10, 0xFFFFA4A4);

        int barX = textX, barY = y + h - 20, barW = right - barX, barH = 7;
        g.fill(barX, barY, barX + barW, barY + barH, 0xFF273343);
        int fillW = (int) (barW * ratio);
        int pulse = (int) (Math.sin(System.currentTimeMillis() / 180.0) * 12.0);
        int barColor = hp > 12 ? 0xFF5FE0B0 : hp > 6 ? 0xFFFFC36E : 0xFFFF6868;
        int green = Math.max(0, Math.min(255, ((barColor >> 8) & 255) + pulse));
        int animatedColor = (barColor & 0xFFFF00FF) | (green << 8);
        g.fill(barX, barY, barX + Math.max(0, fillW), barY + barH, animatedColor);
        String details = showArmor ? "ARMOR " + target.getArmor() : "";
        if (showDistance) {
            String distance = Math.round(Math.sqrt(c.player.squaredDistanceTo(target))) + "m";
            details += (details.isEmpty() ? "" : "   ·   ") + distance;
        }
        if (!details.isEmpty()) ClientFont.draw(g, details, textX, y + h - 34, 0xFFC2D0DE);
    }

    private static boolean settingBool(ClientModule module, String id, boolean fallback) {
        if (module == null || module.setting(id) == null) return fallback;
        return module.setting(id).boolValue();
    }

    private static double settingNumber(ClientModule module, String id, double fallback) {
        if (module == null || module.setting(id) == null) return fallback;
        return module.setting(id).numberValue();
    }

    private static int count(PlayerEntity player, Item item) {
        int total = 0;
        for (int i = 0; i < player.getInventory().size(); i++) {
            var stack = player.getInventory().getStack(i);
            if (stack.isOf(item)) total += stack.getCount();
        }
        return total;
    }

    private static int line(DrawContext g, String text, int x, int y, int color) {
        ClientFont.draw(g, text, x + 2, y, color);
        return y + 12;
    }

    private static void drawKey(DrawContext g, String key, int x, int y, boolean down) {
        panel(g, x, y, 17, 15, down ? 0xFF2C6477 : 0xFF202C3B);
        ClientFont.draw(g, key, x + 5, y + 3, 0xFFF1F6FC);
    }

    private static int drawFindings(DrawContext g, String title, List<BlockPos> positions,
                                    MinecraftClient c, int y, int color) {
        int count = Math.min(positions.size(), 5);
        panel(g, 6, y - 2, 205, 13 + count * 11, 0x990A101B);
        ClientFont.draw(g, title + " [" + positions.size() + "]", 11, y, color);
        y += 13;
        for (int i = 0; i < count; i++) {
            BlockPos p = positions.get(i);
            long distance = Math.round(Math.sqrt(c.player.squaredDistanceTo(p.toCenterPos())));
            ClientFont.draw(g, p.getX() + " " + p.getY() + " " + p.getZ() + "  ·  " + distance + "m", 11, y, 0xFFE3EAF3);
            y += 11;
        }
        return y + 5;
    }

    private static void panel(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(x + 5, y, x + w - 5, y + h, color);
        c.fill(x + 2, y + 3, x + w - 2, y + h - 3, color);
        c.fill(x, y + 5, x + w, y + h - 5, color);
    }
}
