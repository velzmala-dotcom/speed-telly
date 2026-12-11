package dev.sprintbridge.client;

import net.fabricmc.api.ClientModInitializer;

/** Fabric entrypoint. The hooks that Forge delivers as events live in the mixin package. */
public final class SpeedTellyFabric implements ClientModInitializer {
    @Override public void onInitializeClient() { SprintBridge.init(); }
}
