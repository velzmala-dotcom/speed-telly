package dev.sprintbridge.client.mixin;

import dev.sprintbridge.client.SpeedTellyScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.ControlsOptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ControlsOptionsScreen.class)
abstract class ControlsMenuMixin extends Screen {
    protected ControlsMenuMixin(Text title) { super(title); }

    @Inject(method = "init", at = @At("TAIL"))
    private void addSpeedTellyButton(CallbackInfo ci) {
        Screen parent = this;
        addDrawableChild(new ButtonWidget(4, 4, 20, 16, new LiteralText("ST"),
                button -> client.setScreen(new SpeedTellyScreen(parent))));
    }
}
