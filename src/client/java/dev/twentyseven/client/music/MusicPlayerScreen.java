package dev.twentyseven.client.music;

import dev.twentyseven.client.ui.ClientFont;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public final class MusicPlayerScreen extends Screen {
    private final Screen parent;
    private String query = "";
    private int panelX, panelY, panelW, panelH, listY;
    private boolean loading;

    public MusicPlayerScreen(Screen parent) {
        super(Text.literal("2027 Music"));
        this.parent = parent;
    }

    @Override public boolean shouldPause() { return false; }

    @Override protected void init() {
        panelW = Math.min(650, width - 24);
        panelH = Math.min(470, height - 24);
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;
        listY = panelY + 124;
    }

    @Override public void renderBackground(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0xE8070B12);
    }

    @Override public void render(DrawContext c, int mx, int my, float delta) {
        renderBackground(c, mx, my, delta);
        round(c, panelX, panelY, panelW, panelH, 18, 0xF4111926);
        round(c, panelX + 18, panelY + 18, 42, 42, 14, 0xFF173F54);
        ClientFont.draw(c, "27", panelX + 29, panelY + 33, 0xFF73DDF5);
        ClientFont.draw(c, "2027 MUSIC", panelX + 74, panelY + 23, 0xFFF3F7FC);
        ClientFont.draw(c, "Free track search · 30-second previews · no API key", panelX + 74, panelY + 43, 0xFF9BAEC2);

        round(c, panelX + 18, panelY + 76, panelW - 36, 34, 10, 0xFF202C3B);
        ClientFont.draw(c, query.isEmpty() ? "Type a song or artist, then press ENTER" : query,
                panelX + 30, panelY + 88, query.isEmpty() ? 0xFF9BAEC2 : 0xFFEAF2FA);
        ClientFont.draw(c, MusicManager.status(), panelX + 20, panelY + 118, 0xFF73DDF5);

        List<MusicManager.Track> tracks = MusicManager.tracks();
        int shown = Math.min(7, tracks.size());
        for (int i = 0; i < shown; i++) {
            MusicManager.Track track = tracks.get(i);
            int y = listY + i * 42;
            boolean hover = mx >= panelX + 18 && mx <= panelX + panelW - 18 && my >= y && my <= y + 36;
            round(c, panelX + 18, y, panelW - 36, 36, 9, hover ? 0xFF26384A : 0xFF1A2533);
            ClientFont.draw(c, track.title(), panelX + 30, y + 7, 0xFFEAF2FA);
            ClientFont.draw(c, track.artist(), panelX + 30, y + 21, 0xFF9BAEC2);
            ClientFont.draw(c, "PLAY", panelX + panelW - 72, y + 13, 0xFF73DDF5);
        }

        MusicManager.Track playing = MusicManager.playing();
        if (playing != null) {
            round(c, panelX + 18, panelY + panelH - 55, panelW - 36, 35, 9, 0xFF183447);
            ClientFont.draw(c, "NOW PLAYING  " + playing.title(), panelX + 30, panelY + panelH - 42, 0xFF8FE8F8);
            ClientFont.draw(c, "STOP", panelX + panelW - 68, panelY + panelH - 42, 0xFFFFA4A4);
        } else {
            ClientFont.draw(c, "ESC  ·  BACK", panelX + 20, panelY + panelH - 28, 0xFF9BAEC2);
        }
        super.render(c, mx, my, delta);
    }

    @Override public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return super.mouseClicked(click, doubled);
        int mx = (int) click.x(), my = (int) click.y();
        List<MusicManager.Track> tracks = MusicManager.tracks();
        for (int i = 0; i < Math.min(7, tracks.size()); i++) {
            int y = listY + i * 42;
            if (mx >= panelX + 18 && mx <= panelX + panelW - 18 && my >= y && my <= y + 36) {
                MusicManager.play(tracks.get(i));
                return true;
            }
        }
        if (my >= panelY + panelH - 55 && my <= panelY + panelH - 18) MusicManager.stop();
        return true;
    }

    @Override public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_ESCAPE) {
            client.setScreen(parent);
            return true;
        }
        if (input.key() == GLFW.GLFW_KEY_ENTER || input.key() == GLFW.GLFW_KEY_KP_ENTER) {
            MusicManager.search(query);
            return true;
        }
        if (input.key() == GLFW.GLFW_KEY_BACKSPACE && !query.isEmpty()) {
            query = query.substring(0, query.length() - 1);
            return true;
        }
        return true;
    }

    @Override public boolean charTyped(CharInput input) {
        int cp = input.codepoint();
        if (!Character.isISOControl(cp) && query.length() < 72) {
            query += Character.toString(cp);
            return true;
        }
        return false;
    }

    @Override public void close() { client.setScreen(parent); }

    private static void round(DrawContext c, int x, int y, int w, int h, int radius, int color) {
        int r = Math.min(radius, Math.min(w / 2, h / 2));
        for (int row = 0; row < h; row++) {
            int inset = 0;
            if (row < r) { double d = r - row - 0.5; inset = r - (int)Math.floor(Math.sqrt(Math.max(0, r*r-d*d))); }
            else if (row >= h-r) { double d = row - (h-r) + 0.5; inset = r - (int)Math.floor(Math.sqrt(Math.max(0, r*r-d*d))); }
            c.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
        }
    }
}
