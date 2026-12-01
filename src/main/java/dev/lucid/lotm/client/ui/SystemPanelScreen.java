package dev.lucid.lotm.client.ui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * Base class for the custom "System" panel look (manhwa-style translucent holographic window).
 * Not a vanilla screen look: original panel rendering, glowing border, scanline header.
 * Subclasses fill in content. Behavior is inspired by progression-mod main menus (original code/assets).
 */
public abstract class SystemPanelScreen extends Screen {
    protected static final int PANEL_BG = 0xF20A1428;      // near-opaque deep-blue (crisp)
    protected static final int PANEL_BORDER = 0xFF3FC8FF;  // glowing cyan
    protected static final int PANEL_BORDER_GLOW = 0xFF00FFFF; // bright cyan glow
    protected static final int PANEL_HEADER = 0xFF0E2A4A;
    protected static final int PANEL_HEADER_GLOW = 0xFF1E3A5F;
    protected static final int TEXT = 0xFFD8F4FF;
    protected static final int TEXT_DIM = 0xFF80A0C0;

    public int panelX;
    public int panelY;
    public int panelW;
    public int panelH;

    private long animationStartTime = 0;

    protected SystemPanelScreen(Component title) {
        super(title);
        this.animationStartTime = System.currentTimeMillis();
    }

    @Override
    protected void init() {
        panelW = Math.min(420, width - 60);
        panelH = Math.min(300, height - 60);
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // Render vanilla background blur
        this.renderBackground(g, mouseX, mouseY, partialTick);
        
        // Draw the panel
        drawPanel(g, partialTick);
        renderContent(g, mouseX, mouseY, partialTick);
        
        // Render widgets (tab buttons, etc.)
        super.render(g, mouseX, mouseY, partialTick);
    }

    protected void drawPanel(GuiGraphics g, float partialTick) {
        long elapsed = System.currentTimeMillis() - animationStartTime;
        float pulse = (float) (Math.sin(elapsed / 800.0) * 0.15 + 0.85); // Subtle pulse
        
        // Outer glow layers
        for (int i = 3; i >= 1; i--) {
            int alpha = (int) (30 * pulse / i);
            int glowColor = (alpha << 24) | 0x00FFFF;
            g.fill(panelX - i * 2, panelY - i * 2, panelX + panelW + i * 2, panelY + panelH + i * 2, glowColor);
        }

        // Main panel background
        g.fill(panelX, panelY, panelX + panelW, panelY + panelH, PANEL_BG);
        
        // Inner highlight (top-left)
        g.fill(panelX + 1, panelY + 1, panelX + panelW - 1, panelY + 2, 0x403FC8FF);
        g.fill(panelX + 1, panelY + 1, panelX + 2, panelY + panelH - 1, 0x403FC8FF);
        
        // Glowing border
        int borderAlpha = (int) (255 * pulse);
        int borderColor = (borderAlpha << 24) | 0x3FC8FF;
        
        // Top border
        g.fill(panelX, panelY, panelX + panelW, panelY + 2, borderColor);
        // Bottom border
        g.fill(panelX, panelY + panelH - 2, panelX + panelW, panelY + panelH, borderColor);
        // Left border
        g.fill(panelX, panelY, panelX + 2, panelY + panelH, borderColor);
        // Right border
        g.fill(panelX + panelW - 2, panelY, panelX + panelW, panelY + panelH, borderColor);
        
        // Corner accents (small squares at corners)
        int cornerSize = 8;
        g.fill(panelX, panelY, panelX + cornerSize, panelY + 2, PANEL_BORDER_GLOW);
        g.fill(panelX, panelY, panelX + 2, panelY + cornerSize, PANEL_BORDER_GLOW);
        g.fill(panelX + panelW - cornerSize, panelY, panelX + panelW, panelY + 2, PANEL_BORDER_GLOW);
        g.fill(panelX + panelW - 2, panelY, panelX + panelW, panelY + cornerSize, PANEL_BORDER_GLOW);
        g.fill(panelX, panelY + panelH - cornerSize, panelX + 2, panelY + panelH, PANEL_BORDER_GLOW);
        g.fill(panelX, panelY + panelH - 2, panelX + cornerSize, panelY + panelH, PANEL_BORDER_GLOW);
        g.fill(panelX + panelW - cornerSize, panelY + panelH - 2, panelX + panelW, panelY + panelH, PANEL_BORDER_GLOW);
        g.fill(panelX + panelW - 2, panelY + panelH - cornerSize, panelX + panelW, panelY + panelH, PANEL_BORDER_GLOW);

        // Header strip with scanline effect
        g.fill(panelX + 2, panelY + 2, panelX + panelW - 2, panelY + 22, PANEL_HEADER);
        g.fill(panelX + 2, panelY + 2, panelX + panelW - 2, panelY + 4, PANEL_HEADER_GLOW);
        
        // Scanlines on header
        for (int i = 0; i < 20; i += 3) {
            g.fill(panelX + 2, panelY + 2 + i, panelX + panelW - 2, panelY + 3 + i, 0x20000000);
        }
        
        // Title with glow effect
        g.drawString(this.font, this.title, panelX + 12, panelY + 7, TEXT, false);
        
        // Decorative line under header
        g.fill(panelX + 10, panelY + 22, panelX + panelW - 10, panelY + 23, borderColor);
    }

    protected abstract void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick);

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}