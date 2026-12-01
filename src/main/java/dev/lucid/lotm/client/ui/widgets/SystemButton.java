package dev.lucid.lotm.client.ui.widgets;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class SystemButton extends AbstractWidget {
    private final Runnable onPress;
    private boolean hovered;

    public SystemButton(int x, int y, int width, int height, Component message, Runnable onPress) {
        super(x, y, width, height, message);
        this.onPress = onPress;
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        if (this.active && this.visible) {
            onPress.run();
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }

    @Override
    public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (!this.visible) return;

        hovered = isMouseOver(mouseX, mouseY);

        int bgColor = hovered ? 0xFF1E3A5F : 0xFF0A1428;
        int borderColor = hovered ? 0xFF6FD8FF : 0xFF3FC8FF;
        int textColor = hovered ? 0xFFFFFFFF : 0xFFD8F4FF;

        // background
        g.fill(getX(), getY(), getX() + width, getY() + height, bgColor);
        // border
        g.fill(getX(), getY(), getX() + width, getY() + 1, borderColor);
        g.fill(getX(), getY() + height - 1, getX() + width, getY() + height, borderColor);
        g.fill(getX(), getY(), getX() + 1, getY() + height, borderColor);
        g.fill(getX() + width - 1, getY(), getX() + width, getY() + height, borderColor);

        // text - use Minecraft font
        var font = Minecraft.getInstance().font;
        int textX = getX() + (width - font.width(getMessage())) / 2;
        int textY = getY() + (height - 9) / 2;
        g.drawString(font, getMessage(), textX, textY, textColor, false);
    }

    public void setHovered(boolean hovered) {
        this.hovered = hovered;
    }

    public boolean isHovered() {
        return hovered;
    }
}