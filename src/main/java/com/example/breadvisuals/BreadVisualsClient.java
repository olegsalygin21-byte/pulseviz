package com.example.breadvisuals;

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

public class BreadVisualsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();

        KeyMapping menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.breadvisuals.menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_ALT,
                KeyMapping.Category.MISC));

        KeyMapping zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.breadvisuals.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C,
                KeyMapping.Category.MISC));

        KeyMapping hudKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.breadvisuals.hud", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V,
                KeyMapping.Category.MISC));
        KeyMapping brightKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.breadvisuals.bright", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K,
                KeyMapping.Category.MISC));

        KeyMapping pointKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.breadvisuals.waypoint", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B,
                KeyMapping.Category.MISC));

        KeyMapping friendKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.breadvisuals.friend", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G,
                KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                if (client.screen == null) client.setScreen(new MenuScreen());
            }
            while (hudKey.consumeClick()) Hud.visible = !Hud.visible;
            while (brightKey.consumeClick()) Config.toggle("full_bright");
            while (pointKey.consumeClick()) {
                if (client.player != null) Info.waypoint = client.player.blockPosition();
            }
            while (friendKey.consumeClick()) {
                if (client.player != null
                        && client.crosshairPickEntity instanceof net.minecraft.world.entity.player.Player other) {
                    String name = other.getName().getString();
                    client.player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                            name + (Config.toggleFriend(name) ? " теперь друг" : " больше не друг")), true);
                }
            }
            Features.zoom(client, zoomKey.isDown());
            Features.tick(client);
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("breadvisuals", "hud"), Hud::render);

        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanilla -> (graphics, delta) -> {
            if (Config.get("crosshair") && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
                Hud.crosshair(graphics);
            } else {
                vanilla.render(graphics, delta);
            }
        });
    }
}
