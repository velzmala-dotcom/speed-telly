package dev.sprintbridge.client.mixin;

import dev.sprintbridge.client.CreditScreen;
import dev.sprintbridge.client.SprintBridge;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The client tick START/END points the Forge version listens to. */
@Mixin(MinecraftClient.class)
abstract class ClientTickMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void sprintbridge$start(CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient) (Object) this;
        CreditScreen.tick(client);
        SprintBridge.tickLook();
        SprintBridge.queueUse(client);
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void sprintbridge$end(CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient) (Object) this;
        SprintBridge.finishUse(client);
        SprintBridge.nextInputs(client);
    }
}
