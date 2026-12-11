package dev.velz.hitboxes;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;

public class HitboxesClient implements ClientModInitializer {
    public static KeyMapping OPEN_GUI;

    @Override
    public void onInitializeClient() {
        HitboxConfig.load();
        OPEN_GUI = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.hitboxes.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "key.categories.hitboxes"));

        ClientTickEvents.START_CLIENT_TICK.register(mc -> {
            while (OPEN_GUI.consumeClick()) {
                if (mc.screen == null && mc.player != null) mc.setScreen(new HitboxScreen());
            }
            HitboxLogic.tick(mc);
        });
        HitboxRenderer.register();
    }
}
