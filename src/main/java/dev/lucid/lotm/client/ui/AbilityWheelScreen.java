package dev.lucid.lotm.client.ui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class AbilityWheelScreen extends SystemPanelScreen {
    public AbilityWheelScreen() {
        super(Component.translatable("screen.lotm.ability_wheel"));
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.drawString(font, Component.translatable("screen.lotm.ability_wheel.empty"), panelX + 10, panelY + 28, TEXT, false);

        int slot = 24;
        int gap = 6;
        int total = slot * 3 + gap * 2;
        int sx = panelX + (panelW - total) / 2;
        int sy = panelY + panelH - slot - 12;
        for (int i = 0; i < 3; i++) {
            int x = sx + i * (slot + gap);
            g.fill(x, sy, x + slot, sy + slot, 0xFF06101F);
            g.fill(x, sy, x + slot, sy + 1, PANEL_BORDER);
            g.fill(x, sy + slot - 1, x + slot, sy + slot, PANEL_BORDER);
            g.fill(x, sy, x + 1, sy + slot, PANEL_BORDER);
            g.fill(x + slot - 1, sy, x + slot, sy + slot, PANEL_BORDER);
            g.drawString(font, String.valueOf(i + 1), x + slot / 2 - 2, sy + slot / 2 - 4, TEXT, false);
        }
    }
}