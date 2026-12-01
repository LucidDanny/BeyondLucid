package dev.lucid.lotm.client.ui;

import dev.lucid.lotm.state.PlayerState;
import dev.lucid.lotm.state.PlayerStateProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class StatusScreen extends SystemPanelScreen {
    public StatusScreen() {
        super(Component.translatable("screen.lotm.status"));
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int x = panelX + 10;
        int y = panelY + 28;
        if (Minecraft.getInstance().player == null) return;
        PlayerState state = Minecraft.getInstance().player.getData(PlayerStateProvider.type());

        g.drawString(font, Component.translatable("screen.lotm.status.pathway", state.pathway().toString()), x, y, TEXT, false); y += 12;
        g.drawString(font, Component.translatable("screen.lotm.status.sequence", state.sequence()), x, y, TEXT, false); y += 12;
        g.drawString(font, Component.translatable("screen.lotm.status.spirituality", (int) state.spirituality(), (int) state.maxSpirituality()), x, y, TEXT, false); y += 12;
        g.drawString(font, Component.translatable("screen.lotm.status.digestion", (int) state.digestion()), x, y, TEXT, false); y += 12;
        g.drawString(font, Component.translatable("screen.lotm.status.madness", (int) state.madness()), x, y, TEXT, false); y += 12;
        if (state.isLostControl()) {
            g.drawString(font, Component.translatable("screen.lotm.status.lost_control"), x, y, 0xFFFF6060, false);
        }
    }
}