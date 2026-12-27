package com.oai.mouthblade.client.screen;

import com.oai.mouthblade.network.MouthbladeNetwork;
import com.oai.mouthblade.network.WheelActionPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MouthbladeWheelScreen extends Screen {
    private static final String[] LABELS = {
            "护住我！", "追猎模式！", "治疗一下！", "照亮前路！",
            "标记目标！", "震开它们！", "带我撤离！", "停止/恢复攻击"
    };
    private static final String[] HINTS = {
            "防护与吸收护盾", "力量与速度提升", "生命恢复", "夜视持续一段时间",
            "标记最近的敌对生物", "震退并伤害周围敌人", "向视线方向短距闪避", "切换副手自动攻击"
    };

    public MouthbladeWheelScreen() {
        super(Component.literal("万象 · 战术轮盘"));
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int cy = height / 2;
        int radius = Math.min(112, Math.max(82, Math.min(width, height) / 2 - 28));
        int buttonW = 104;
        int buttonH = 24;
        for (int i = 0; i < 8; i++) {
            final int action = i;
            double angle = -Math.PI / 2.0 + i * (Math.PI / 4.0);
            int x = cx + (int)Math.round(Math.cos(angle) * radius) - buttonW / 2;
            int y = cy + (int)Math.round(Math.sin(angle) * radius) - buttonH / 2;
            addRenderableWidget(Button.builder(Component.literal((i + 1) + ". " + LABELS[i]),
                    button -> choose(action)).bounds(x, y, buttonW, buttonH).build());
        }
    }

    private void choose(int action) {
        MouthbladeNetwork.CHANNEL.sendToServer(new WheelActionPacket(action));
        onClose();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int cx = width / 2;
        int cy = height / 2;
        int panelW = Math.min(340, width - 24);
        int panelH = Math.min(300, height - 24);
        graphics.fill(cx - panelW / 2, cy - panelH / 2, cx + panelW / 2, cy + panelH / 2, 0xD9161C2A);
        graphics.fill(cx - 2, cy - 2, cx + 2, cy + 2, 0xFF42BDF4);
        graphics.drawCenteredString(font, Component.literal("万 象 · 战 术 轮 盘"), cx, cy - 20, 0xFFB8E9FF);
        graphics.drawCenteredString(font, Component.literal("选择一句话，让我替你办事"), cx, cy - 7, 0xFFE0E8F0);
        graphics.drawCenteredString(font, Component.literal("V 打开  ·  ESC 关闭"), cx, cy + 12, 0xFF8C9BAF);
        super.render(graphics, mouseX, mouseY, partialTick);
        int hovered = -1;
        for (int i = 0; i < LABELS.length; i++) {
            var child = children().get(i);
            if (child instanceof Button button && button.isHovered()) hovered = i;
        }
        if (hovered >= 0) {
            graphics.drawCenteredString(font, Component.literal(HINTS[hovered]), cx, cy + 34, 0xFF79D5FF);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
