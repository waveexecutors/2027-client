package dev.twentyseven.client.ui;

import dev.twentyseven.client.ClientSettings;
import dev.twentyseven.client.module.ClientModule;
import dev.twentyseven.client.module.ModuleCategory;
import dev.twentyseven.client.module.ModuleRegistry;
import dev.twentyseven.client.ui.ClientFont;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.util.List;
import java.util.Locale;

public final class ClickGuiScreen extends Screen {
    private static final int BG = 0xF20B101A, PANEL = 0xFF121A27, CARD = 0xFF1B2635;
    private static final int HOVER = 0xFF243449, TEXT = 0xFFF1F6FC, MUTED = 0xFF9BAEC2;
    private static final int ACCENT = 0xFF72DDF4, ACCENT_DARK = 0xFF234B5B;
    private ModuleCategory selected = ModuleCategory.COMBAT;
    private String search = "", lastHover = "";
    private int panelX, panelY, panelW, panelH, contentX, contentY, contentW, contentBottom, columns = 2;
    private float scroll, targetScroll, openAmount;

    public ClickGuiScreen() { super(Text.literal("2027 Client")); }
    @Override public boolean shouldPause() { return false; }

    @Override protected void init() {
        panelW = Math.min(870, Math.max(330, width - 20));
        panelH = Math.min(540, Math.max(280, height - 20));
        panelX = (width - panelW) / 2; panelY = (height - panelH) / 2;
        contentX = panelX + Math.min(184, Math.max(130, panelW / 4));
        contentY = panelY + 112; contentBottom = panelY + panelH - 42;
        contentW = panelX + panelW - contentX - 24; columns = contentW < 390 ? 1 : 2;
    }

    @Override public void renderBackground(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0xB9000000);
    }

    @Override public void render(DrawContext c, int mx, int my, float delta) {
        renderBackground(c, mx, my, delta);
        float ease = ClientSettings.smoothAnimations ? Math.min(1.0F, Math.max(0.08F, delta * 0.34F)) : 1.0F;
        openAmount += (1.0F - openAmount) * ease;
        scroll += (targetScroll - scroll) * (ClientSettings.smoothAnimations ? 0.24F : 1.0F);
        int dy = Math.round((1.0F - openAmount) * 12.0F), accent = accentColor();

        rounded(c, panelX, panelY + dy, panelW, panelH, 18, BG);
        rounded(c, panelX + 1, panelY + dy + 1, panelW - 2, 61, 17, PANEL);
        c.fill(panelX + 18, panelY + dy + 60, panelX + panelW - 18, panelY + dy + 61, 0xFF2A394C);
        rounded(c, panelX + 18, panelY + dy + 17, 30, 30, 10, 0xFF1C3D50);
        draw(c, "27", panelX + 23, panelY + dy + 25, accent);
        draw(c, "2027 CLIENT", panelX + 59, panelY + dy + 17, TEXT);
        draw(c, "FABRIC 1.21.11  ·  MODULAR CLIENT", panelX + 59, panelY + dy + 35, MUTED);

        int searchW = Math.min(205, Math.max(105, panelW / 4)), searchX = panelX + panelW - searchW - 22;
        rounded(c, searchX, panelY + dy + 17, searchW, 31, 10, 0xFF202C3B);
        draw(c, search.isEmpty() ? "Search modules  /" : search, searchX + 11, panelY + dy + 28,
                search.isEmpty() ? MUTED : TEXT);

        String hoverId = "";
        int sx = panelX + 18, sy = panelY + 82 + dy;
        for (ModuleCategory category : ModuleCategory.values()) {
            int y = sy + category.ordinal() * 42;
            boolean active = selected == category, over = mx >= sx && mx <= contentX - 14 && my >= y && my <= y + 33;
            if (active || over) rounded(c, sx, y, contentX - sx - 14, 33, 10, active ? 0xFF243B50 : 0xFF1A2839);
            String icon = switch (category) {
                case COMBAT -> "C"; case MOVEMENT -> "M"; case RENDER -> "R";
                case PLAYER -> "P"; case WORLD -> "W"; case CLIENT -> "UI";
            };
            draw(c, icon, sx + 11, y + 12, active ? accent : MUTED);
            draw(c, category.title(), sx + 34, y + 12, active ? TEXT : MUTED);
            if (over) hoverId = "tab-" + category.name();
        }
        draw(c, selected.title().toUpperCase(Locale.ROOT), contentX, panelY + 82 + dy, TEXT);
        draw(c, selected == ModuleCategory.WORLD ? "Loaded-terrain scans · results appear on HUD" : "Left click toggles · right click opens module settings.",
                contentX, panelY + 98 + dy, MUTED);

        List<ClientModule> modules = filtered();
        int gap = 10, cardW = (contentW - gap * (columns - 1)) / columns;
        int rows = (modules.size() + columns - 1) / columns;
        int settingsRows = selected == ModuleCategory.CLIENT ? (4 + columns - 1) / columns : 0;
        int visualRows = selected == ModuleCategory.RENDER
                ? (ClientSettings.visualOptions().size() + columns - 1) / columns : 0;
        int maxScroll = Math.max(0, (rows + settingsRows + visualRows) * 68 - (contentBottom - contentY) + 8);
        targetScroll = Math.max(0, Math.min(targetScroll, maxScroll));

        for (int i = 0; i < modules.size(); i++) {
            ClientModule m = modules.get(i);
            int col = i % columns, row = i / columns;
            int x = contentX + col * (cardW + gap), y = contentY + row * 68 - Math.round(scroll);
            if (y + 58 < contentY || y > contentBottom) continue;
            boolean over = mx >= x && mx <= x + cardW && my >= y && my <= y + 58;
            if (over) hoverId = "module-" + m.id();
            rounded(c, x, y, cardW, 58, 11, over ? HOVER : CARD);
            draw(c, m.name(), x + 13, y + 12, TEXT);
            String desc = m.description();
            int max = Math.max(16, (cardW - 78) / 6);
            if (desc.length() > max) desc = desc.substring(0, max - 1) + "…";
            draw(c, desc, x + 13, y + 32, MUTED);
            drawToggle(c, x + cardW - 48, y + 19, m.enabled(), accent);
        }

        if (selected == ModuleCategory.RENDER) {
            List<ClientSettings.VisualOption> visuals = ClientSettings.visualOptions();
            for (int i = 0; i < visuals.size(); i++) {
                ClientSettings.VisualOption option = visuals.get(i);
                int col = i % columns, row = rows + i / columns;
                int x = contentX + col * (cardW + gap), y = contentY + row * 68 - Math.round(scroll);
                if (y + 58 < contentY || y > contentBottom) continue;
                boolean over = mx >= x && mx <= x + cardW && my >= y && my <= y + 58;
                if (over) hoverId = "visual-" + option.id();
                rounded(c, x, y, cardW, 58, 11, over ? HOVER : CARD);
                draw(c, option.label(), x + 13, y + 13, TEXT);
                draw(c, "HUD / visual overlay", x + 13, y + 33, MUTED);
                drawToggle(c, x + cardW - 48, y + 19, ClientSettings.visualEnabled(option.id()), accent);
            }
        }

        if (selected == ModuleCategory.CLIENT) {
            String[] labels = {"UI hover / toggle sounds", "Smooth GUI animation", "Rainbow accent", "Finder HUD"};
            boolean[] values = {ClientSettings.uiSounds, ClientSettings.smoothAnimations, ClientSettings.rainbowAccent, ClientSettings.finderHud};
            for (int i = 0; i < labels.length; i++) {
                int col = i % columns, row = rows + i / columns;
                int x = contentX + col * (cardW + gap), y = contentY + row * 68 - Math.round(scroll);
                if (y + 58 < contentY || y > contentBottom) continue;
                boolean over = mx >= x && mx <= x + cardW && my >= y && my <= y + 58;
                if (over) hoverId = "setting-" + i;
                rounded(c, x, y, cardW, 58, 11, over ? HOVER : CARD);
                draw(c, labels[i], x + 13, y + 21, TEXT);
                drawToggle(c, x + cardW - 48, y + 19, values[i], accent);
            }
        }
        if (modules.isEmpty() && selected != ModuleCategory.CLIENT)
            draw(c, "No modules in this category match your search.", contentX, contentY + 4, MUTED);
        draw(c, "RIGHT SHIFT  ·  CLOSE", panelX + panelW - 142, panelY + panelH - 24, MUTED);
        draw(c, "2027", panelX + 20, panelY + panelH - 24, accent);
        if (!hoverId.isEmpty() && !hoverId.equals(lastHover)) sound(1.25F, 0.28F);
        lastHover = hoverId;
        super.render(c, mx, my, delta);
    }

    private List<ClientModule> filtered() {
        return ModuleRegistry.in(selected).stream().filter(m -> search.isBlank()
                || m.name().toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT))
                || m.description().toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT))).toList();
    }

    @Override public boolean mouseClicked(Click click, boolean doubled) {
        int mx = (int) Math.round(click.x()), my = (int) Math.round(click.y());
        if (click.button() == 1) {
            List<ClientModule> configure = filtered();
            int gap = 10, cardW = (contentW - gap * (columns - 1)) / columns;
            for (int i = 0; i < configure.size(); i++) {
                int col = i % columns, row = i / columns;
                int x = contentX + col * (cardW + gap), y = contentY + row * 68 - Math.round(scroll);
                if (mx >= x && mx <= x + cardW && my >= y && my <= y + 58) {
                    client.setScreen(new ModuleSettingsScreen(this, configure.get(i)));
                    return true;
                }
            }
            return true;
        }
        if (click.button() != 0) return super.mouseClicked(click, doubled);
        int sx = panelX + 18, sy = panelY + 82;
        for (ModuleCategory category : ModuleCategory.values()) {
            int y = sy + category.ordinal() * 42;
            if (mx >= sx && mx <= contentX - 14 && my >= y && my <= y + 33) {
                selected = category; targetScroll = 0; scroll = 0; sound(1.0F, 0.45F); return true;
            }
        }
        List<ClientModule> modules = filtered();
        int gap = 10, cardW = (contentW - gap * (columns - 1)) / columns, rows = (modules.size() + columns - 1) / columns;
        for (int i = 0; i < modules.size(); i++) {
            int col = i % columns, row = i / columns;
            int x = contentX + col * (cardW + gap), y = contentY + row * 68 - Math.round(scroll);
            if (mx >= x && mx <= x + cardW && my >= y && my <= y + 58) {
                ClientModule m = modules.get(i); m.toggle(); ModuleRegistry.saveSettings();
                sound(m.enabled() ? 1.16F : 0.84F, 0.65F); return true;
            }
        }
        if (selected == ModuleCategory.RENDER) {
            List<ClientSettings.VisualOption> visuals = ClientSettings.visualOptions();
            for (int i = 0; i < visuals.size(); i++) {
                int col = i % columns, row = rows + i / columns;
                int x = contentX + col * (cardW + gap), y = contentY + row * 68 - Math.round(scroll);
                if (mx >= x && mx <= x + cardW && my >= y && my <= y + 58) {
                    ClientSettings.toggleVisual(visuals.get(i).id());
                    ClientSettings.save();
                    sound(1.0F, 0.55F);
                    return true;
                }
            }
        }
        if (selected == ModuleCategory.CLIENT) for (int i = 0; i < 4; i++) {
            int col = i % columns, row = rows + i / columns;
            int x = contentX + col * (cardW + gap), y = contentY + row * 68 - Math.round(scroll);
            if (mx >= x && mx <= x + cardW && my >= y && my <= y + 58) {
                switch (i) {
                    case 0 -> ClientSettings.uiSounds = !ClientSettings.uiSounds;
                    case 1 -> ClientSettings.smoothAnimations = !ClientSettings.smoothAnimations;
                    case 2 -> ClientSettings.rainbowAccent = !ClientSettings.rainbowAccent;
                    case 3 -> ClientSettings.finderHud = !ClientSettings.finderHud;
                }
                ClientSettings.save(); sound(1.0F, 0.55F); return true;
            }
        }
        return true;
    }

    @Override public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        if (mx >= contentX && mx <= panelX + panelW - 10) { targetScroll = Math.max(0, targetScroll - (float) vertical * 46.0F); return true; }
        return super.mouseScrolled(mx, my, horizontal, vertical);
    }
    @Override public boolean keyPressed(KeyInput input) {
        int key = input.key();
        if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        if (key == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) { search = search.substring(0, search.length() - 1); targetScroll = 0; return true; }
        return true;
    }
    @Override public boolean charTyped(CharInput input) {
        int cp = input.codepoint();
        if (!Character.isISOControl(cp) && search.length() < 32) { search += Character.toString(cp); targetScroll = 0; return true; }
        return false;
    }
    private void sound(float pitch, float volume) {
        if (ClientSettings.uiSounds) MinecraftClient.getInstance().getSoundManager()
                .play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, pitch));
    }
    private int accentColor() {
        if (!ClientSettings.rainbowAccent) return ACCENT;
        float h = (System.currentTimeMillis() % 5200L) / 5200.0F * 6.0F, f = h - (int) h, q = 1.0F - f;
        float r, g, b;
        switch (((int) h) % 6) {
            case 0 -> { r=1; g=f; b=0; } case 1 -> { r=q; g=1; b=0; }
            case 2 -> { r=0; g=1; b=f; } case 3 -> { r=0; g=q; b=1; }
            case 4 -> { r=f; g=0; b=1; } default -> { r=1; g=0; b=q; }
        }
        return 0xFF000000 | ((int)(r*255)<<16) | ((int)(g*255)<<8) | (int)(b*255);
    }
    private void drawToggle(DrawContext c, int x, int y, boolean active, int accent) {
        rounded(c, x, y, 35, 20, 10, active ? ACCENT_DARK : 0xFF354256);
        rounded(c, x + (active ? 18 : 2), y + 2, 16, 16, 8, active ? accent : 0xFF9BAEC2);
    }
    private void draw(DrawContext c, String value, int x, int y, int color) {
        ClientFont.draw(c, value, x, y, color);
    }
    private static void rounded(DrawContext c, int x, int y, int w, int h, int radius, int color) {
        int r = Math.min(radius, Math.min(w / 2, h / 2));
        for (int row=0; row<h; row++) {
            int inset=0;
            if (row<r) { double dy=r-row-0.5; inset=r-(int)Math.floor(Math.sqrt(Math.max(0.0, r*r-dy*dy))); }
            else if (row>=h-r) { double dy=row-(h-r)+0.5; inset=r-(int)Math.floor(Math.sqrt(Math.max(0.0, r*r-dy*dy))); }
            c.fill(x+inset, y+row, x+w-inset, y+row+1, color);
        }
    }
}
