package dev.sprintbridge.client.mixin;

import dev.sprintbridge.client.BridgeInputHook;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The local player's tick START, before movement input is read. */
@Mixin(ClientPlayerEntity.class)
abstract class PlayerTickMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void sprintbridge$beforeMovement(CallbackInfo ci) {
        BridgeInputHook.beforeMovement((ClientPlayerEntity) (Object) this);
    }
}
