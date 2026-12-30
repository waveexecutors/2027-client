package dev.twentyseven.client.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class ClientFont {
    private static final Identifier FONT = Identifier.of("twentyseven", "roboto");
    private ClientFont() { }
    public static Text styled(String text) {
        return Text.literal(text).setStyle(Style.EMPTY.withFont(FONT));
    }
    public static void draw(DrawContext context, String text, int x, int y, int color) {
        context.drawText(MinecraftClient.getInstance().textRenderer, styled(text), x, y, color, false);
    }
}
