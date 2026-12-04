package com.example.blockesp;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class BlockESPConfigScreen extends Screen {
    private EditBox blockInput;

    public BlockESPConfigScreen(Component title) {
        super(title);
    }

    @Override
    protected void init() {
        this.blockInput = new EditBox(this.font, this.width / 2 - 100, this.height / 2 - 30, 200, 20, Component.literal("Block ID"));
        this.blockInput.setMaxLength(256);
        this.blockInput.setValue(BlockESPClient.selectedBlockId);
        this.addRenderableWidget(this.blockInput);

        // Toggle Button
        this.addRenderableWidget(Button.builder(Component.literal("ESP: " + (BlockESPClient.espEnabled ? "ON" : "OFF")), button -> {
            BlockESPClient.espEnabled = !BlockESPClient.espEnabled;
            button.setMessage(Component.literal("ESP: " + (BlockESPClient.espEnabled ? "ON" : "OFF")));
        }).bounds(this.width / 2 - 100, this.height / 2, 200, 20).build());

        // Save & Close Button
        this.addRenderableWidget(Button.builder(Component.literal("Save & Close"), button -> {
            BlockESPClient.selectedBlockId = this.blockInput.getValue().trim();
            this.onClose();
        }).bounds(this.width / 2 - 100, this.height / 2 + 25, 200, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 70, 0xFFFFFFFF);
        graphics.drawCenteredString(this.font, Component.literal("Enter Block ID (e.g., minecraft:diamond_ore):"), this.width / 2, this.height / 2 - 45, 0xFFAAAAAA);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }
}
