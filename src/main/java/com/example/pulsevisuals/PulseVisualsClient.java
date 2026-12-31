package com.example.pulsevisuals;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class PulseVisualsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();

        KeyMapping menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.pulsevisuals.menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_ALT,
                KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                if (client.screen == null) client.setScreen(new MenuScreen());
            }
            Features.tick(client);
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("pulsevisuals", "hud"), Hud::render);

        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanilla -> (graphics, delta) -> {
            if (Config.get("crosshair") && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
                Hud.crosshair(graphics);
            } else {
                vanilla.render(graphics, delta);
            }
        });
    }
}
