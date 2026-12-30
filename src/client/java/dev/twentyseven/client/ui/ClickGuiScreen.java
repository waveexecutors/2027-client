package dev.twentyseven.client.ui;

import dev.twentyseven.client.module.ClientModule;
import dev.twentyseven.client.module.ModuleCategory;
import dev.twentyseven.client.module.ModuleRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.Locale;

public final class ClickGuiScreen extends Screen {
    private static final int BG = 0xF20D111A;
    private static final int PANEL = 0xF8171E2B;
    private static final int CARD = 0xFF202A3A;
    private static final int CARD_HOVER = 0xFF273448;
    private static final int TEXT = 0xFFF2F6FC;
    private static final int MUTED = 0xFF9EACC0;
    private static final int ACCENT = 0xFF73D7F2;
    private static final int ACCENT_DARK = 0xFF234B5B;

    private ModuleCategory selected = ModuleCategory.MOVEMENT;
    private String search = "";
    private int panelX, panelY, panelW, panelH;
    private int contentX, contentY, contentW;
    private int columns = 2;

    public ClickGuiScreen() { super(Text.literal("2027 Client")); }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    protected void init() {
        panelW = Math.min(820, Math.max(320, width - 20));
        panelH = Math.min(510, Math.max(250, height - 20));
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;
        contentX = panelX + Math.min(174, Math.max(126, panelW / 4));
        contentY = panelY + 94;
        contentW = panelX + panelW - contentX - 24;
        columns = contentW < 390 ? 1 : 2;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xA8000000);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        rounded(context, panelX, panelY, panelW, panelH, 18, BG);
        rounded(context, panelX + 1, panelY + 1, panelW - 2, 54, 17, 0xFF151C28);
        context.fill(panelX + 18, panelY + 53, panelX + panelW - 18, panelY + 54, 0xFF2B3748);
        rounded(context, panelX + 18, panelY + 17, 28, 28, 9, ACCENT_DARK);
        draw(context, "27", panelX + 24, panelY + 24, ACCENT);
        draw(context, "2027 CLIENT", panelX + 57, panelY + 18, TEXT);
        draw(context, "FABRIC 1.21.11  /  BUILD 0.1.0", panelX + 57, panelY + 34, MUTED);

        int sideX = panelX + 18;
        int sideY = panelY + 76;
        for (ModuleCategory category : ModuleCategory.values()) {
            int y = sideY + category.ordinal() * 39;
            boolean active = category == selected;
            if (active) rounded(context, sideX, y, contentX - sideX - 14, 31, 9, 0xFF26394B);
            draw(context, category.title(), sideX + 12, y + 10, active ? ACCENT : MUTED);
        }

        draw(context, selected.title().toUpperCase(Locale.ROOT), contentX, panelY + 72, TEXT);
        draw(context, "Toggle modules. More controls will appear as modules grow.", contentX, panelY + 87, MUTED);

        int searchW = Math.min(190, Math.max(100, panelW / 4));
        int searchX = panelX + panelW - searchW - 22;
        rounded(context, searchX, panelY + 15, searchW, 29, 9, 0xFF202A38);
        draw(context, search.isEmpty() ? "Search modules  /" : search, searchX + 10, panelY + 25, search.isEmpty() ? MUTED : TEXT);

        List<ClientModule> modules = ModuleRegistry.in(selected).stream()
                .filter(module -> search.isBlank()
                        || module.name().toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT))
                        || module.description().toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT)))
                .toList();
        int gap = 10;
        int cardW = (contentW - gap * (columns - 1)) / columns;
        for (int i = 0; i < modules.size(); i++) {
            ClientModule module = modules.get(i);
            int col = i % columns;
            int row = i / columns;
            int x = contentX + col * (cardW + gap);
            int y = contentY + row * 66;
            boolean hover = mouseX >= x && mouseX <= x + cardW && mouseY >= y && mouseY <= y + 56;
            rounded(context, x, y, cardW, 56, 10, hover ? CARD_HOVER : CARD);
            draw(context, module.name(), x + 13, y + 12, TEXT);
            String desc = module.description();
            if (desc.length() > Math.max(12, cardW / 7)) desc = desc.substring(0, Math.max(9, cardW / 7 - 1)) + "…";
            draw(context, desc, x + 13, y + 30, MUTED);
            int toggleX = x + cardW - 48;
            rounded(context, toggleX, y + 18, 35, 19, 9, module.enabled() ? ACCENT_DARK : 0xFF354052);
            rounded(context, toggleX + (module.enabled() ? 18 : 2), y + 20, 15, 15, 7, module.enabled() ? ACCENT : 0xFF9AA8BA);
        }

        if (modules.isEmpty()) draw(context, "No modules match this view yet.", contentX, contentY + 4, MUTED);
        draw(context, "RIGHT SHIFT  ·  CLOSE", panelX + panelW - 142, panelY + panelH - 24, MUTED);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int mx = (int) Math.round(click.x());
        int my = (int) Math.round(click.y());
        if (click.button() != 0) return super.mouseClicked(click, doubled);

        int sideX = panelX + 18;
        int sideY = panelY + 76;
        for (ModuleCategory category : ModuleCategory.values()) {
            int y = sideY + category.ordinal() * 39;
            if (mx >= sideX && mx <= contentX - 14 && my >= y && my <= y + 31) {
                selected = category;
                return true;
            }
        }

        int gap = 10;
        int cardW = (contentW - gap * (columns - 1)) / columns;
        List<ClientModule> modules = ModuleRegistry.in(selected).stream()
                .filter(module -> search.isBlank()
                        || module.name().toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT))
                        || module.description().toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT)))
                .toList();
        for (int i = 0; i < modules.size(); i++) {
            int col = i % columns;
            int row = i / columns;
            int x = contentX + col * (cardW + gap);
            int y = contentY + row * 66;
            if (mx >= x && mx <= x + cardW && my >= y && my <= y + 56) {
                modules.get(i).toggle();
                return true;
            }
        }
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.key();
        if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        if (key == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            return true;
        }
        return true;
    }

    @Override
    public boolean charTyped(CharInput input) {
        int codepoint = input.codepoint();
        if (!Character.isISOControl(codepoint) && search.length() < 32) {
            search += Character.toString(codepoint);
            return true;
        }
        return false;
    }

    private void draw(DrawContext context, String value, int x, int y, int color) {
        context.drawText(MinecraftClient.getInstance().textRenderer, value, x, y, color, false);
    }

    private static void rounded(DrawContext context, int x, int y, int w, int h, int radius, int color) {
        int r = Math.min(radius, Math.min(w / 2, h / 2));
        for (int row = 0; row < h; row++) {
            int inset = 0;
            if (row < r) {
                double dy = r - row - 0.5;
                inset = r - (int) Math.floor(Math.sqrt(Math.max(0.0, r * r - dy * dy)));
            } else if (row >= h - r) {
                double dy = row - (h - r) + 0.5;
                inset = r - (int) Math.floor(Math.sqrt(Math.max(0.0, r * r - dy * dy)));
            }
            context.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
        }
    }
}
