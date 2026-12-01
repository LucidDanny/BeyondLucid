package dev.lucid.lotm.client.ui.tabs;

import dev.lucid.lotm.client.ui.LotmMenuScreen;
import dev.lucid.lotm.state.PlayerState;
import dev.lucid.lotm.state.PlayerStateProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import dev.lucid.lotm.state.ProgressData;

public class StatusTab implements MenuTab {
    @Override
    public void render(LotmMenuScreen screen, GuiGraphics g, int mouseX, int mouseY, int contentStartY, float partialTick) {
        int x = screen.panelX + 10;
        int y = contentStartY + 4;
        if (Minecraft.getInstance().player == null) return;
        PlayerState state = Minecraft.getInstance().player.getData(PlayerStateProvider.type());
        var font = Minecraft.getInstance().font;

        g.drawString(font, Component.translatable("screen.lotm.status.pathway", state.pathway().toString()), x, y, 0xFFD8F4FF, false); y += 12;
        g.drawString(font, Component.translatable("screen.lotm.status.sequence", state.sequence()), x, y, 0xFFD8F4FF, false); y += 12;
        g.drawString(font, Component.translatable("screen.lotm.status.spirituality", (int) state.spirituality(), (int) state.maxSpirituality()), x, y, 0xFFD8F4FF, false); y += 12;
        g.drawString(font, Component.translatable("screen.lotm.status.digestion", (int) state.digestion()), x, y, 0xFFD8F4FF, false); y += 12;
        g.drawString(font, Component.translatable("screen.lotm.status.madness", (int) state.madness()), x, y, 0xFFD8F4FF, false); y += 12;
        if (state.isLostControl()) {
            g.drawString(font, Component.translatable("screen.lotm.status.lost_control"), x, y, 0xFFFF6060, false);
            y += 12;
        }

        ProgressData progress = Minecraft.getInstance().player.getData(PlayerStateProvider.progressType());
        y += 4;
        g.drawString(font, Component.translatable("screen.lotm.status.insight", progress.insight()), x, y, 0xFFC8A0FF, false); y += 12;
        if (progress.hasScenario()) {
            g.drawString(font, Component.translatable("screen.lotm.status.scenario", progress.scenarioCompleted() ? 100 : progress.scenarioTicksLeft() / 20), x, y, 0xFFFFD070, false); y += 12;
        }
        if (!progress.titles().isEmpty()) {
            g.drawString(font, Component.translatable("screen.lotm.status.titles", progress.titles().size()), x, y, 0xFFA0E0FF, false); y += 12;
            for (net.minecraft.resources.ResourceLocation id : progress.titles()) {
                g.drawString(font, Component.translatable("title.lotm." + id.getPath() + ".name"), x + 10, y, 0xFFD8F4FF, false); y += 11;
            }
        }
    }
}