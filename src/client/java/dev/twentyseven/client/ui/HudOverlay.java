package dev.twentyseven.client.ui;

import dev.twentyseven.client.ClientSettings;
import dev.twentyseven.client.TwentySevenClient;
import dev.twentyseven.client.emote.EmoteManager;
import dev.twentyseven.client.module.ModuleRegistry;
import dev.twentyseven.client.module.impl.FinderModules;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import java.util.List;

public final class HudOverlay {
    private HudOverlay() { }
    public static void register() {
        HudElementRegistry.addLast(Identifier.of(TwentySevenClient.MOD_ID, "client_overlay"), (graphics, delta) -> {
            MinecraftClient c = MinecraftClient.getInstance();
            if (c.player == null || c.world == null) return;
            int y = 8;
            if (!EmoteManager.activeName().isEmpty())
                ClientFont.draw(graphics, "EMOTE  " + EmoteManager.activeName(), 8, c.getWindow().getScaledHeight() - 30, 0xFF8FE8F8);
            var radar = ModuleRegistry.byId("player-radar");
            if (radar != null && radar.enabled()) {
                graphics.fill(6, y - 2, 184, y + 42, 0x990A101B);
                ClientFont.draw(graphics, "PLAYER RADAR", 11, y, 0xFF72DDF4);
                y += 12;
                int shown = 0;
                for (var player : c.world.getPlayers()) {
                    if (player == c.player || shown >= 3) continue;
                    long dist = Math.round(Math.sqrt(c.player.squaredDistanceTo(player)));
                    ClientFont.draw(graphics, player.getName().getString() + "  " + dist + "m", 11, y, 0xFFE6EDF7);
                    y += 10; shown++;
                }
            }
            if (!ClientSettings.finderHud) return;
            var base = ModuleRegistry.byId("base-finder");
            if (base instanceof FinderModules.BaseFinder finder && base.enabled())
                y = draw(graphics, "BASE FINDER", finder.findings(), c, y, 0xFF72DDF4);
            var chunk = ModuleRegistry.byId("chunk-finder");
            if (chunk instanceof FinderModules.ChunkFinder finder && chunk.enabled())
                draw(graphics, "CHUNK FINDER", finder.findings(), c, y, 0xFF9BE38C);
        });
    }
    private static int draw(net.minecraft.client.gui.DrawContext g, String title, List<BlockPos> positions,
                            MinecraftClient c, int y, int color) {
        int count = Math.min(positions.size(), 5);
        g.fill(6, y - 2, 205, y + 13 + count * 11, 0x990A101B);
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
}
