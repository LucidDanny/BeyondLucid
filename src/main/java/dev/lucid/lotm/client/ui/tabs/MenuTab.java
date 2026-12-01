package dev.lucid.lotm.client.ui.tabs;

import dev.lucid.lotm.client.ui.LotmMenuScreen;
import net.minecraft.client.gui.GuiGraphics;

public interface MenuTab {
    void render(LotmMenuScreen screen, GuiGraphics g, int mouseX, int mouseY, int contentStartY, float partialTick);
    default void init(LotmMenuScreen screen) {}
}