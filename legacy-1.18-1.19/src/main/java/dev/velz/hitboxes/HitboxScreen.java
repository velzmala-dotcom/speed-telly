package dev.velz.hitboxes;

import java.util.Locale;
import java.util.function.IntConsumer;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;

/** GUI gaya Minecraft default (tombol & slider vanilla). */
public class HitboxScreen extends Screen {
    private Button enableBtn, showBtn, playersBtn, mobsBtn, animalsBtn;

    public HitboxScreen() {
        super(Compat.text("Hitboxes"));
    }

    private static String onOff(boolean b) { return b ? "ON" : "OFF"; }

    @Override
    protected void init() {
        int x = this.width / 2 - 100;
        int y = this.height / 4 - 8;

        enableBtn = addRenderableWidget(Compat.button(x, y, 200, 20, Compat.text(""), b -> {
            HitboxConfig.enabled = !HitboxConfig.enabled; refresh();
        }));
        addRenderableWidget(new IntSlider(x, y + 24, 200, 20, "Width", HitboxConfig.width, v -> HitboxConfig.width = v));
        addRenderableWidget(new IntSlider(x, y + 48, 200, 20, "Height", HitboxConfig.height, v -> HitboxConfig.height = v));
        showBtn = addRenderableWidget(Compat.button(x, y + 72, 200, 20, Compat.text(""), b -> {
            HitboxConfig.showBox = !HitboxConfig.showBox; refresh();
        }));
        playersBtn = addRenderableWidget(Compat.button(x, y + 96, 64, 20, Compat.text(""), b -> {
            HitboxConfig.players = !HitboxConfig.players; refresh();
        }));
        mobsBtn = addRenderableWidget(Compat.button(x + 68, y + 96, 64, 20, Compat.text(""), b -> {
            HitboxConfig.mobs = !HitboxConfig.mobs; refresh();
        }));
        animalsBtn = addRenderableWidget(Compat.button(x + 136, y + 96, 64, 20, Compat.text(""), b -> {
            HitboxConfig.animals = !HitboxConfig.animals; refresh();
        }));
        addRenderableWidget(Compat.button(x, y + 124, 200, 20, Compat.text("Done"), b -> this.onClose()));
        refresh();
    }

    private void refresh() {
        enableBtn.setMessage(Compat.text("Hitboxes: " + (HitboxConfig.enabled ? "Enable" : "Disable")));
        showBtn.setMessage(Compat.text("Show Hitbox: " + onOff(HitboxConfig.showBox)));
        playersBtn.setMessage(Compat.text("Players: " + onOff(HitboxConfig.players)));
        mobsBtn.setMessage(Compat.text("Mobs: " + onOff(HitboxConfig.mobs)));
        animalsBtn.setMessage(Compat.text("Animals: " + onOff(HitboxConfig.animals)));
    }

    @Override
    public void render(PoseStack ps, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(ps);
        drawCenteredString(ps, this.font, this.title, this.width / 2, this.height / 4 - 26, 0xFFFFFF);
        super.render(ps, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void removed() { HitboxConfig.save(); }

    private static final class IntSlider extends AbstractSliderButton {
        private final String name;
        private final IntConsumer setter;

        IntSlider(int x, int y, int w, int h, String name, int value, IntConsumer setter) {
            super(x, y, w, h, Compat.text(""), value / 100.0D);
            this.name = name;
            this.setter = setter;
            updateMessage();
        }

        private int get() { return (int) Math.round(this.value * 100.0D); }

        @Override
        protected void updateMessage() {
            int v = get();
            setMessage(Compat.text(name + ": " + v + " (+" + String.format(Locale.ROOT, "%.2f", v * HitboxConfig.BLOCKS_PER_POINT) + " block)"));
        }

        @Override
        protected void applyValue() { setter.accept(get()); }
    }
}
