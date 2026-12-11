package dev.sprintbridge.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

/** Public bridge from the mixin package to package-private logic. */
public final class BridgeInputHook {
    private BridgeInputHook() {}
    public static void beforeMovement(ClientPlayerEntity player) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (player != client.player) return;
        SprintBridge.finishUse(client);
        BridgeMovementInput.prepare(player);
    }
}
