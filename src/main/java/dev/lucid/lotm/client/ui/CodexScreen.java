package dev.lucid.lotm.client.ui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class CodexScreen extends SystemPanelScreen {
    public CodexScreen() {
        super(Component.translatable("screen.lotm.codex"));
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.drawString(font, Component.translatable("screen.lotm.codex.empty"), panelX + 10, panelY + 28, TEXT, false);
    }
}