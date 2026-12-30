package dev.twentyseven.client.module;

import dev.twentyseven.client.ui.ClientFont;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class ModuleSettingsScreen extends Screen {
    private final Screen parent;
    private final ClientModule module;
    private int panelX, panelY, panelW, panelH;
    private float scroll;

    public ModuleSettingsScreen(Screen parent, ClientModule module) {
        super(Text.literal("2027 · " + module.name()));
        this.parent = parent;
        this.module = module;
    }

    @Override public boolean shouldPause() { return false; }

    @Override protected void init() {
        panelW = Math.min(560, Math.max(270, width - 24));
        panelH = Math.min(520, Math.max(220, height - 24));
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;
    }

    @Override public void renderBackground(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0xC9000000);
    }

    @Override public void render(DrawContext c, int mx, int my, float delta) {
        renderBackground(c, mx, my, delta);
        rounded(c, panelX, panelY, panelW, panelH, 17, 0xF4111926);
        rounded(c, panelX + 17, panelY + 16, 34, 34, 10, 0xFF1C4052);
        ClientFont.draw(c, "27", panelX + 27, panelY + 27, 0xFF72DDF4);
        ClientFont.draw(c, module.name().toUpperCase(), panelX + 64, panelY + 19, 0xFFF1F6FC);
        ClientFont.draw(c, "MODULE CONFIGURATION  ·  RIGHT CLICK MODULES TO OPEN", panelX + 64, panelY + 37, 0xFF9BAEC2);
        c.fill(panelX + 18, panelY + 61, panelX + panelW - 18, panelY + 62, 0xFF2A394C);

        int top = panelY + 76;
        int bottom = panelY + panelH - 38;
        int rowHeight = 48;
        int contentHeight = module.settings().size() * rowHeight;
        int maxScroll = Math.max(0, contentHeight - (bottom - top));
        scroll = Math.max(0, Math.min(scroll, maxScroll));

        if (module.settings().isEmpty()) {
            ClientFont.draw(c, "This module has no editable settings yet.", panelX + 24, top + 8, 0xFF9BAEC2);
        } else {
            for (int i = 0; i < module.settings().size(); i++) {
                ModuleSetting setting = module.settings().get(i);
                int y = top + i * rowHeight - Math.round(scroll);
                if (y + 40 < top || y > bottom) continue;
                boolean hover = mx >= panelX + 18 && mx <= panelX + panelW - 18 && my >= y && my <= y + 40;
                rounded(c, panelX + 18, y, panelW - 36, 40, 9, hover ? 0xFF26384C : 0xFF1B2736);
                ClientFont.draw(c, setting.label(), panelX + 30, y + 8, 0xFFEAF1F8);
                ClientFont.draw(c, setting.type() == ModuleSetting.Type.NUMBER ? "−     " + setting.displayValue() + "     +" : setting.displayValue(),
                        panelX + panelW - 150, y + 13, setting.type() == ModuleSetting.Type.BOOLEAN && setting.boolValue()
                                ? 0xFF83E6C3 : 0xFF8FDFF1);
            }
        }

        ClientFont.draw(c, "TAP LEFT / RIGHT TO ADJUST VALUES  ·  ESC BACK", panelX + 20, panelY + panelH - 24, 0xFF9BAEC2);
        super.render(c, mx, my, delta);
    }

    @Override public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return super.mouseClicked(click, doubled);
        int top = panelY + 76;
        int y = (int) click.y();
        int index = (int) Math.floor((y - top + scroll) / 48.0);
        if (index < 0 || index >= module.settings().size()) return true;
        int rowY = top + index * 48 - Math.round(scroll);
        if (y < rowY || y > rowY + 40) return true;
        ModuleSetting setting = module.settings().get(index);
        if (setting.type() == ModuleSetting.Type.NUMBER) {
            setting.adjust(click.x() < panelX + panelW / 2.0 ? -1 : 1);
        } else {
            setting.toggle();
        }
        ModuleRegistry.saveSettings();
        return true;
    }

    @Override public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        scroll = Math.max(0, scroll - (float) vertical * 42.0F);
        return true;
    }

    @Override public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_ESCAPE || input.key() == GLFW.GLFW_KEY_BACKSPACE) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override public void close() { client.setScreen(parent); }

    private static void rounded(DrawContext c, int x, int y, int w, int h, int radius, int color) {
        int r = Math.min(radius, Math.min(w / 2, h / 2));
        for (int row = 0; row < h; row++) {
            int inset = 0;
            if (row < r) { double d = r - row - 0.5; inset = r - (int) Math.floor(Math.sqrt(Math.max(0, r * r - d * d))); }
            else if (row >= h - r) { double d = row - (h - r) + 0.5; inset = r - (int) Math.floor(Math.sqrt(Math.max(0, r * r - d * d))); }
            c.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
        }
    }
}
