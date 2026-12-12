package dev.sprintbridge.client;

import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;

final class MenuArt {
    private MenuArt() {}

    static void panel(MatrixStack m, int x, int y, int w, int h) {
        rounded(m, x, y, w, h, 0xffeeeeee);
        rounded(m, x + 1, y + 1, w - 2, h - 2, 0xff111214);
    }

    private static void rounded(MatrixStack m, int x, int y, int w, int h, int color) {
        DrawableHelper.fill(m, x + 2, y, x + w - 2, y + h, color);
        DrawableHelper.fill(m, x, y + 2, x + 2, y + h - 2, color);
        DrawableHelper.fill(m, x + w - 2, y + 2, x + w, y + h - 2, color);
    }

    static void centered(MatrixStack m, net.minecraft.client.font.TextRenderer font, String text, int x, int y, int color) {
        font.drawWithShadow(m, text, x - font.getWidth(text) / 2, y, color);
    }
}
