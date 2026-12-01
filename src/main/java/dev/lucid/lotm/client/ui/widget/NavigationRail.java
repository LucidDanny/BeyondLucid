package dev.lucid.lotm.client.ui.widget;

import dev.lucid.lotm.client.ui.CharacterDossierScreen;
import dev.lucid.lotm.client.ui.theme.LotmUiPalette;
import dev.lucid.lotm.client.ui.theme.LotmUiStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.function.Consumer;

/**
 * Vertical navigation rail for the character dossier.
 * Shows icon + label for each page.
 */
public class NavigationRail extends AbstractWidget {
    private final List<NavItem> items;
    private final Consumer<CharacterDossierScreen.PageId> onSelect;
    private CharacterDossierScreen.PageId selected;

    public record NavItem(CharacterDossierScreen.PageId pageId, String translationKey, String iconPath) {}

    public NavigationRail(int x, int y, int width, int height, List<NavItem> items, Consumer<CharacterDossierScreen.PageId> onSelect) {
        super(x, y, width, height, Component.empty());
        this.items = items;
        this.onSelect = onSelect;
        this.selected = items.isEmpty() ? null : items.get(0).pageId();
    }

    public void setSelected(CharacterDossierScreen.PageId pageId) {
        this.selected = pageId;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        // Narration not implemented for navigation rail
    }

    @Override
    public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (!this.visible) return;

        var font = Minecraft.getInstance().font;
        int itemHeight = 36;
        int iconSize = 20;
        int startY = getY() + 12;

        for (int i = 0; i < items.size(); i++) {
            NavItem item = items.get(i);
            int iy = startY + i * itemHeight;
            boolean isSelected = item.pageId() == selected;
            boolean isHovered = isMouseOver(mouseX, mouseY) && mouseX >= getX() && mouseX <= getX() + width && mouseY >= iy && mouseY <= iy + itemHeight;

            // Background
            int bgColor;
            if (isSelected) {
                bgColor = LotmUiPalette.BUTTON_SELECTED;
            } else if (isHovered) {
                bgColor = LotmUiPalette.BUTTON_HOVER;
            } else {
                bgColor = 0x00000000; // transparent
            }

            if (bgColor != 0x00000000) {
                g.fill(getX() + 4, iy, getX() + width - 4, iy + itemHeight, bgColor);
                // Selection indicator
                if (isSelected) {
                    g.fill(getX(), iy + 4, getX() + 3, iy + itemHeight - 4, LotmUiPalette.GOLD);
                }
            }

            // Icon placeholder (draw a simple glyph)
            int iconX = getX() + 12;
            int iconY = iy + (itemHeight - iconSize) / 2;
            g.fill(iconX, iconY, iconX + iconSize, iconY + iconSize, isSelected ? LotmUiPalette.GOLD : LotmUiPalette.MUTED);

            // Label
            String label = Component.translatable(item.translationKey()).getString();
            int labelX = iconX + iconSize + 10;
            int labelY = iy + (itemHeight - 9) / 2;
            int textColor = isSelected ? LotmUiPalette.GOLD : (isHovered ? LotmUiPalette.IVORY : LotmUiPalette.MUTED);
            g.drawString(font, label, labelX, labelY, textColor, false);
        }
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        int itemHeight = 36;
        int startY = getY() + 12;
        int relativeY = (int) (mouseY - startY);
        int index = relativeY / itemHeight;

        if (index >= 0 && index < items.size()) {
            NavItem item = items.get(index);
            if (item.pageId() != selected) {
                selected = item.pageId();
                onSelect.accept(item.pageId());
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && isMouseOver(mouseX, mouseY)) {
            onClick(mouseX, mouseY);
            return true;
        }
        return false;
    }
}