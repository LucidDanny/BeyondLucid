package dev.lucid.lotm.client.ui.theme;

import net.minecraft.client.gui.GuiGraphics;

/**
 * Shared drawing helpers for the LOTM UI.
 * Keeps rendering logic out of page/widget classes.
 */
public final class LotmUiStyle {
    private LotmUiStyle() {}

    /** Draws the main dossier panel with double-line frame and corner accents. */
    public static void drawDossierPanel(GuiGraphics g, int x, int y, int w, int h) {
        // Outer shadow/glow layers
        for (int i = 3; i >= 1; i--) {
            int alpha = 18 / i;
            int color = (alpha << 24) | 0x000000;
            g.fill(x - i, y - i, x + w + i, y + h + i, color);
        }

        // Main panel
        g.fill(x, y, x + w, y + h, LotmUiPalette.PANEL);

        // Inner highlight (top/left)
        g.fill(x + 1, y + 1, x + w - 1, y + 2, 0x20FFFFFF);
        g.fill(x + 1, y + 1, x + 2, y + h - 1, 0x20FFFFFF);

        // Double-line frame
        // Outer frame
        g.fill(x, y, x + w, y + 2, LotmUiPalette.BORDER);
        g.fill(x, y + h - 2, x + w, y + h, LotmUiPalette.BORDER);
        g.fill(x, y, x + 2, y + h, LotmUiPalette.BORDER);
        g.fill(x + w - 2, y, x + w, y + h, LotmUiPalette.BORDER);

        // Inner frame (inset by 4)
        g.fill(x + 4, y + 4, x + w - 4, y + 5, LotmUiPalette.BORDER_DIM);
        g.fill(x + 4, y + h - 5, x + w - 4, y + h - 4, LotmUiPalette.BORDER_DIM);
        g.fill(x + 4, y + 4, x + 5, y + h - 4, LotmUiPalette.BORDER_DIM);
        g.fill(x + w - 5, y + 4, x + w - 4, y + h - 4, LotmUiPalette.BORDER_DIM);

        // Corner accents (gold)
        int cs = 10;
        g.fill(x, y, x + cs, y + 2, LotmUiPalette.GOLD);
        g.fill(x, y, x + 2, y + cs, LotmUiPalette.GOLD);
        g.fill(x + w - cs, y, x + w, y + 2, LotmUiPalette.GOLD);
        g.fill(x + w - 2, y, x + w, y + cs, LotmUiPalette.GOLD);
        g.fill(x, y + h - cs, x + 2, y + h, LotmUiPalette.GOLD);
        g.fill(x, y + h - 2, x + cs, y + h, LotmUiPalette.GOLD);
        g.fill(x + w - cs, y + h - 2, x + w, y + h, LotmUiPalette.GOLD);
        g.fill(x + w - 2, y + h - cs, x + w, y + h, LotmUiPalette.GOLD);
    }

    /** Draws a card/raised surface. */
    public static void drawCard(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, LotmUiPalette.PANEL_RAISED);
        g.fill(x, y, x + w, y + 1, LotmUiPalette.BORDER);
        g.fill(x, y + h - 1, x + w, y + h, LotmUiPalette.BORDER);
        g.fill(x, y, x + 1, y + h, LotmUiPalette.BORDER);
        g.fill(x + w - 1, y, x + w, y + h, LotmUiPalette.BORDER);
    }

    /** Draws an inset/recessed surface. */
    public static void drawInset(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, LotmUiPalette.PANEL_INSET);
        g.fill(x, y, x + w, y + 1, LotmUiPalette.BORDER);
        g.fill(x + w - 1, y, x + w, y + h, LotmUiPalette.BORDER);
    }

    /** Draws a button background with state. */
    public static void drawButton(GuiGraphics g, int x, int y, int w, int h, boolean hovered, boolean focused, boolean selected) {
        int bg = selected ? LotmUiPalette.BUTTON_SELECTED
                : (hovered ? LotmUiPalette.BUTTON_HOVER : LotmUiPalette.BUTTON_NORMAL);
        if (focused) bg = LotmUiPalette.BUTTON_PRESSED;

        g.fill(x, y, x + w, y + h, bg);

        int borderColor = selected ? LotmUiPalette.GOLD : (hovered ? LotmUiPalette.GOLD_DIM : LotmUiPalette.BORDER);
        g.fill(x, y, x + w, y + 1, borderColor);
        g.fill(x, y + h - 1, x + w, y + h, borderColor);
        g.fill(x, y, x + 1, y + h, borderColor);
        g.fill(x + w - 1, y, x + w, y + h, borderColor);

        if (focused) {
            g.fill(x + 1, y + 1, x + w - 1, y + 2, LotmUiPalette.FOCUS_RING);
            g.fill(x + 1, y + 1, x + 2, y + h - 1, LotmUiPalette.FOCUS_RING);
            g.fill(x + w - 2, y + 1, x + w - 1, y + h - 1, LotmUiPalette.FOCUS_RING);
            g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, LotmUiPalette.FOCUS_RING);
        }
    }

    /** Draws a progress bar. */
    public static void drawProgressBar(GuiGraphics g, int x, int y, int w, int h, float progress, int fillColor, int trackColor) {
        // Track
        g.fill(x, y, x + w, y + h, trackColor);
        g.fill(x, y, x + w, y + 1, LotmUiPalette.BORDER);
        g.fill(x, y + h - 1, x + w, y + h, LotmUiPalette.BORDER);
        g.fill(x, y, x + 1, y + h, LotmUiPalette.BORDER);
        g.fill(x + w - 1, y, x + w, y + h, LotmUiPalette.BORDER);

        // Fill
        int fillW = (int) (w * Math.clamp(progress, 0.0f, 1.0f));
        if (fillW > 0) {
            g.fill(x, y, x + fillW, y + h, fillColor);
        }
    }

    /** Draws a resource bar with label and numeric value. */
    public static void drawResourceBar(GuiGraphics g, net.minecraft.client.gui.Font font, int x, int y, int w, int h,
                                       String label, int current, int max, int fillColor, int trackColor) {
        float progress = max > 0 ? (float) current / max : 0.0f;
        drawProgressBar(g, x, y, w, h, progress, fillColor, trackColor);

        // Label
        String text = label + " " + current + " / " + max;
        int textX = x + (w - font.width(text)) / 2;
        int textY = y + (h - 9) / 2;
        g.drawString(font, text, textX, textY, LotmUiPalette.IVORY, true);
    }

    /** Draws a simple tooltip background. */
    public static void drawTooltipBackground(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x - 4, y - 4, x + w + 4, y + h + 4, 0xE00D0C12);
        g.fill(x - 4, y - 4, x + w + 4, y - 3, LotmUiPalette.GOLD);
        g.fill(x - 4, y + h + 3, x + w + 4, y + h + 4, LotmUiPalette.GOLD);
        g.fill(x - 4, y - 4, x - 3, y + h + 4, LotmUiPalette.GOLD);
        g.fill(x + w + 3, y - 4, x + w + 4, y + h + 4, LotmUiPalette.GOLD);
    }
}