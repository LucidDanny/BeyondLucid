package dev.lucid.lotm.client.ui.tabs;

import dev.lucid.lotm.client.ui.LotmMenuScreen;
import dev.lucid.lotm.state.PlayerStateProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import dev.lucid.lotm.state.ProgressData;

public class TitlesTab implements MenuTab {
    @Override
    public void render(LotmMenuScreen screen, GuiGraphics g, int mouseX, int mouseY, int contentStartY, float partialTick) {
        int x = screen.panelX + 10;
        int y = contentStartY + 4;
        if (Minecraft.getInstance().player == null) return;
        ProgressData progress = Minecraft.getInstance().player.getData(PlayerStateProvider.progressType());
        var font = Minecraft.getInstance().font;

        g.drawString(font, Component.translatable("screen.lotm.titles.header"), x, y, 0xFFD8F4FF, false);
        y += 18;

        if (progress.titles().isEmpty()) {
            g.drawString(font, Component.translatable("screen.lotm.titles.none"), x, y, 0xFFA0A0A0, false);
            y += 12;
        } else {
            for (net.minecraft.resources.ResourceLocation id : progress.titles()) {
                g.drawString(font, Component.translatable("title.lotm." + id.getPath() + ".name"), x, y, 0xFFD8F4FF, false); y += 12;
                g.drawString(font, Component.translatable("title.lotm." + id.getPath() + ".desc"), x + 10, y, 0xFFA0E0FF, false); y += 11;
            }
        }

        y += 6;
        g.drawString(font, Component.translatable("screen.lotm.titles.total_known", 3), x, y, 0xFF808080, false);
    }
}