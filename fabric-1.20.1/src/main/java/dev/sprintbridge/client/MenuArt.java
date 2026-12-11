package dev.sprintbridge.client;

import net.minecraft.client.gui.DrawContext;

final class MenuArt {
    private MenuArt() {}

    static void panel(DrawContext m, int x, int y, int w, int h) {
        rounded(m, x, y, w, h, 0xffeeeeee);
        rounded(m, x + 1, y + 1, w - 2, h - 2, 0xff111214);
    }

    private static void rounded(DrawContext m, int x, int y, int w, int h, int color) {
        m.fill(x + 2, y, x + w - 2, y + h, color);
        m.fill(x, y + 2, x + 2, y + h - 2, color);
        m.fill(x + w - 2, y + 2, x + w, y + h - 2, color);
    }

    static void centered(DrawContext m, net.minecraft.client.font.TextRenderer font, String text, int x, int y, int color) {
        m.drawTextWithShadow(font, text, x - font.getWidth(text) / 2, y, color);
    }
}
