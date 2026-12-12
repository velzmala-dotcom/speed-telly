package dev.sprintbridge.client;

import java.util.function.Supplier;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;
import org.lwjgl.glfw.GLFW;

public final class SpeedTellyScreen extends Screen {
    private final Screen parent;
    private int left, top, panelWidth;
    private static final int PANEL_HEIGHT = 190;

    public SpeedTellyScreen(Screen parent) {
        super(new LiteralText("Speed Telly settings"));
        this.parent = parent;
    }

    @Override protected void init() {
        panelWidth = Math.min(316, width - 8);
        left = (width - panelWidth) / 2;
        top = (height - PANEL_HEIGHT) / 2;
        int x = left + 12;
        int full = panelWidth - 24;
        int half = (full - 4) / 2;
        option(x, top + 51, half, () -> "Place turn: " + (SprintBridge.settings().turnRight() ? "Right" : "Left"),
                SprintBridge::toggleTurnDirection);
        option(x + half + 4, top + 51, half, () -> "Offsets: " + (SprintBridge.settings().centered() ? "Center" : "Side"),
                () -> client.setScreen(new OffsetScreen(this)));
        option(x, top + 74, full, () -> new TranslatableText(SprintBridge.settings().changeBlocks()
                ? "sprintbridge.blocks_changer.on" : "sprintbridge.blocks_changer.off").getString(), SprintBridge::toggleBlockStacks);
        option(x, top + 97, full, () -> new TranslatableText(SprintBridge.missQueued()
                ? "sprintbridge.miss_queued" : "sprintbridge.queue_miss").getString(), SprintBridge::queueMiss);
        addDrawableChild(new TurnSlider(x, top + 121, full, SprintBridge.settings().turnWhilePlacing()));
        int third = (full - 8) / 3;
        option(x, top + 159, third, () -> "Presets", () -> client.setScreen(new PresetScreen(this)));
        option(x + third + 4, top + 159, third, () -> "Credits", () -> client.setScreen(new ContributorScreen(this)));
        option(x + 2 * (third + 4), top + 159, full - 2 * (third + 4), () -> "Done", this::onClose);
    }

    private final class TurnSlider extends SliderWidget {
        TurnSlider(int x, int y, int width, int percent) {
            super(x, y, width, 20, LiteralText.EMPTY, percent / 100.0);
            updateMessage();
        }

        private int percent() { return (int) Math.round(value * 100); }

        @Override protected void applyValue() { SprintBridge.setPlacementTurnAmount(percent()); }

        @Override protected void updateMessage() {
            setMessage(new LiteralText("Extra last-block turn: " + percent() + "%"));
        }

        @Override public boolean keyPressed(int key, int scancode, int modifiers) {
            if (key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_RIGHT) {
                value = Compat.clamp(percent() + (key == GLFW.GLFW_KEY_RIGHT ? 1 : -1), 0, 100) / 100.0;
                applyValue();
                updateMessage();
                return true;
            }
            return super.keyPressed(key, scancode, modifiers);
        }
    }

    private void option(int x, int y, int width, Supplier<String> label, Runnable change) {
        addDrawableChild(new ButtonWidget(x, y, width, 20, new LiteralText(label.get()), button -> {
            change.run();
            button.setMessage(new LiteralText(label.get()));
        }));
    }

    @Override public void onClose() { client.setScreen(parent); }

    @Override public void render(MatrixStack m, int mouseX, int mouseY, float delta) {
        MenuArt.panel(m, left, top, panelWidth, PANEL_HEIGHT);
        if (CreditArtwork.available()) CreditArtwork.drawHeading(m, width, top + 9);
        else MenuArt.centered(m, textRenderer, "By DanielAtias", width / 2, top + 11, 0xffffff);
        MenuArt.centered(m, textRenderer, textRenderer.trimToWidth("Last 4BF: " + SprintBridge.lastOpener(), panelWidth - 20),
                width / 2, top + 32, 0xdddddd);
        MenuArt.centered(m, textRenderer, "Last speed: " + SprintBridge.lastSpeed(), width / 2, top + 146, 0xdddddd);
        super.render(m, mouseX, mouseY, delta);
    }
}
