package dev.lucid.lotm.client.ui.tabs;

import dev.lucid.lotm.client.ui.LotmMenuScreen;
import dev.lucid.lotm.core.LotmConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class SettingsTab implements MenuTab {
    @Override
    public void render(LotmMenuScreen screen, GuiGraphics g, int mouseX, int mouseY, int contentStartY, float partialTick) {
        int x = screen.panelX + 10;
        int y = contentStartY + 4;
        var font = Minecraft.getInstance().font;

        g.drawString(font, Component.translatable("screen.lotm.settings.header"), x, y, 0xFFD8F4FF, false);
        y += 18;

        g.drawString(font, Component.translatable("screen.lotm.settings.madness",
                LotmConfig.ENABLE_MADNESS.get() ? "ON" : "OFF"), x, y, 0xFFD8F4FF, false); y += 14;
        g.drawString(font, Component.translatable("screen.lotm.settings.spirit_regen",
                String.format("%.1f/s", LotmConfig.SPIRITUALITY_REGEN.get())), x, y, 0xFFD8F4FF, false); y += 14;
        g.drawString(font, Component.translatable("screen.lotm.settings.particle_budget",
                LotmConfig.PARTICLE_BUDGET.get()), x, y, 0xFFD8F4FF, false); y += 14;

        y += 6;
        g.drawString(font, Component.translatable("screen.lotm.settings.server_note"), x, y, 0xFF808080, false);
    }
}