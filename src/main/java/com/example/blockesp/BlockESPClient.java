package com.example.blockesp;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class BlockESPClient implements ClientModInitializer {
    public static KeyMapping espKeyBinding;
    public static String selectedBlockId = "minecraft:diamond_ore";
    public static boolean espEnabled = true;

    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("blockesp", "general")
    );

    @Override
    public void onInitializeClient() {
        espKeyBinding = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.blockesp.open_gui",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_O,
                CATEGORY
        ));

        ESPRenderer.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (espKeyBinding.consumeClick()) {
                if (client.player != null) {
                    client.setScreen(new BlockESPConfigScreen(Component.literal("Block ESP Settings")));
                }
            }
        });
    }
}
