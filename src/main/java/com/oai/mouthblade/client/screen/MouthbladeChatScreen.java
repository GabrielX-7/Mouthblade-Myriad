package com.oai.mouthblade.client.screen;

import com.oai.mouthblade.network.ChatMessagePacket;
import com.oai.mouthblade.network.MouthbladeNetwork;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MouthbladeChatScreen extends Screen {
    private EditBox input;

    public MouthbladeChatScreen() {
        super(Component.literal("与万象交谈"));
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        input = new EditBox(this.font, center - 125, this.height / 2 + 8, 250, 20,
                Component.literal("输入你想对万象说的话……"));
        input.setMaxLength(256);
        addRenderableWidget(input);
        addRenderableWidget(Button.builder(Component.literal("发送"), button -> sendMessage())
                .bounds(center - 40, this.height / 2 + 38, 80, 20).build());
        setInitialFocus(input);
    }

    private void sendMessage() {
        if (input == null) return;
        String message = input.getValue().trim();
        if (!message.isEmpty()) {
            MouthbladeNetwork.CHANNEL.sendToServer(new ChatMessagePacket(message));
            onClose();
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 257 || keyCode == 335) {
            sendMessage();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int center = this.width / 2;
        graphics.drawCenteredString(this.font, Component.literal("「万象」通讯链路"), center, this.height / 2 - 48, 0xA56BFF);
        graphics.drawCenteredString(this.font, Component.literal("说吧，我听着。尽量说点有意思的。"), center, this.height / 2 - 27, 0xD0D0D0);
        graphics.drawCenteredString(this.font, Component.literal("Enter 发送   ·   Esc 关闭   ·   默认快捷键 V"), center, this.height / 2 + 68, 0x888888);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}