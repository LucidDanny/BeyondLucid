package dev.lucid.lotm.client.ui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class CodexScreen extends SystemPanelScreen {
    public CodexScreen() {
        super(Component.translatable("screen.lotm.codex"));
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int x = panelX + 10;
        int y = panelY + 28;
        g.drawString(font, Component.translatable("screen.lotm.codex.fool"), x, y, TEXT, false); y += 14;
        g.drawString(font, Component.translatable("screen.lotm.codex.seer"), x, y, TEXT, false); y += 14;
        g.drawString(font, Component.translatable("screen.lotm.codex.seer.hint"), x, y, TEXT, false);
    }
}