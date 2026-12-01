package dev.lucid.lotm.client.ui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Base class for the custom "System" panel look (manhwa-style translucent holographic window).
 * Not a vanilla screen look: original panel rendering, glowing border, scanline header.
 * Subclasses fill in content. Behavior is inspired by progression-mod main menus (original code/assets).
 */
public abstract class SystemPanelScreen extends Screen {
    protected static final int PANEL_BG = 0xF20A1428;      // near-opaque deep-blue (crisp)
    protected static final int PANEL_BORDER = 0xFF3FC8FF;  // glowing cyan
    protected static final int PANEL_HEADER = 0xFF0E2A4A;
    protected static final int TEXT = 0xFFD8F4FF;

    protected int panelX;
    protected int panelY;
    protected int panelW;
    protected int panelH;

    protected SystemPanelScreen(Component title) {
        super(title);
    }

    @Override
    protected void init() {
        panelW = Math.min(360, width - 40);
        panelH = Math.min(240, height - 40);
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // super.render() already renders the background (single blur) + renderables.
        // Draw the panel on top so it stays crisp (do NOT call renderBackground again).
        super.render(g, mouseX, mouseY, partialTick);
        drawPanel(g);
        renderContent(g, mouseX, mouseY, partialTick);
    }

    protected void drawPanel(GuiGraphics g) {
        g.fill(panelX, panelY, panelX + panelW, panelY + panelH, PANEL_BG);
        // glowing border
        g.fill(panelX, panelY, panelX + panelW, panelY + 1, PANEL_BORDER);
        g.fill(panelX, panelY + panelH - 1, panelX + panelW, panelY + panelH, PANEL_BORDER);
        g.fill(panelX, panelY, panelX + 1, panelY + panelH, PANEL_BORDER);
        g.fill(panelX + panelW - 1, panelY, panelX + panelW, panelY + panelH, PANEL_BORDER);
        // header strip
        g.fill(panelX + 1, panelY + 1, panelX + panelW - 1, panelY + 20, PANEL_HEADER);
        g.drawString(this.font, this.title, panelX + 8, panelY + 6, TEXT, false);
    }

    protected abstract void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick);

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}