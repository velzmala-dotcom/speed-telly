package dev.sprintbridge.client.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.sprintbridge.client.SprintBridge;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
abstract class MouseMixin {
    @Inject(method = "updateMouse", at = @At("HEAD"))
    private void sprintbridge$sampleTurn(CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        SprintBridge.frameLook(client, client.getTickDelta());
    }

    @WrapWithCondition(method = "updateMouse", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/network/ClientPlayerEntity;changeLookDirection(DD)V"))
    private boolean sprintbridge$keepPlacementAngle(ClientPlayerEntity player, double dx, double dy) {
        return !SprintBridge.controlsLook();
    }
}
