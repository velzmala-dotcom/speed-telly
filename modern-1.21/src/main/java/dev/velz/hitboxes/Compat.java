package dev.velz.hitboxes;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Varian 1.21 - 1.21.1. */
public final class Compat {
    private Compat() {}

    public static Component text(String s) {
        return Component.literal(s);
    }

    public static Button button(int x, int y, int w, int h, Component text, Button.OnPress press) {
        return Button.builder(text, press).bounds(x, y, w, h).build();
    }

    public static float partialTick(WorldRenderContext ctx) {
        return ctx.tickCounter().getGameTimeDeltaPartialTick(false);
    }
}
