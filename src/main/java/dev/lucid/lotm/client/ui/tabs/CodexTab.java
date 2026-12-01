package dev.lucid.lotm.client.ui.tabs;

import dev.lucid.lotm.client.ui.LotmMenuScreen;
import dev.lucid.lotm.state.PlayerState;
import dev.lucid.lotm.state.PlayerStateProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class CodexTab implements MenuTab {
    @Override
    public void render(LotmMenuScreen screen, GuiGraphics g, int mouseX, int mouseY, int contentStartY, float partialTick) {
        int x = screen.panelX + 10;
        int y = contentStartY + 4;
        if (Minecraft.getInstance().player == null) return;
        PlayerState state = Minecraft.getInstance().player.getData(PlayerStateProvider.type());
        var font = Minecraft.getInstance().font;

        g.drawString(font, Component.translatable("screen.lotm.codex.fool"), x, y, 0xFFD8F4FF, false); y += 14;
        g.drawString(font, Component.translatable("screen.lotm.codex.seer"), x, y, 0xFFD8F4FF, false); y += 14;
        g.drawString(font, Component.translatable("screen.lotm.codex.seer.hint"), x, y, 0xFFD8F4FF, false); y += 14;

        if (state.isBeyonder()) {
            g.drawString(font, Component.translatable("screen.lotm.codex.pathway", state.pathway().toString()), x, y, 0xFF6FD8FF, false); y += 12;
            g.drawString(font, Component.translatable("screen.lotm.codex.sequence", state.sequence()), x, y, 0xFF6FD8FF, false); y += 12;
        } else {
            g.drawString(font, Component.translatable("screen.lotm.codex.not_beyonder"), x, y, 0xFFA0A0A0, false);
        }
    }
}