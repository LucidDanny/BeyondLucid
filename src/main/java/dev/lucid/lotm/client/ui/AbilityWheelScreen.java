package dev.lucid.lotm.client.ui;

import dev.lucid.lotm.ability.Ability;
import dev.lucid.lotm.client.LotmKeybinds;
import dev.lucid.lotm.network.UseAbilityPacket;
import dev.lucid.lotm.state.PlayerStateProvider;
import dev.lucid.lotm.state.ProgressData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class AbilityWheelScreen extends Screen {
    private int expandTicks = 0;
    private static final int EXPAND_DURATION = 6;
    private static final int MAX_RADIUS = 140;
    private static final int SEGMENT_RADIUS = 48;

    public AbilityWheelScreen() {
        super(Component.translatable("screen.lotm.ability_wheel"));
    }

    @Override
    protected void init() {
        expandTicks = 0;
    }

    @Override
    public void tick() {
        super.tick();

        if (expandTicks < EXPAND_DURATION) {
            expandTicks++;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !LotmKeybinds.WHEEL.isDown()) {
            // Release detected - activate highlighted slot
            int highlighted = getHighlightedSlot(mc, mc.mouseHandler.xpos(), mc.mouseHandler.ypos());
            if (highlighted >= 0) {
                UseAbilityPacket.send(highlighted);
            }
            mc.setScreen(null);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // Render the world behind (don't call super.render which would dim the screen)
        this.renderBackground(g, mouseX, mouseY, partialTick);

        if (Minecraft.getInstance().player == null) return;

        ProgressData progress = Minecraft.getInstance().player.getData(PlayerStateProvider.progressType());
        var wheelSlots = progress.wheelSlots();

        if (wheelSlots.isEmpty()) return;

        int centerX = width / 2;
        int centerY = height / 2;

        float expandProgress = Mth.clamp((float) expandTicks / EXPAND_DURATION, 0.0F, 1.0F);
        float easedProgress = Mth.sin(expandProgress * (float) Math.PI / 2);
        int currentRadius = (int) (MAX_RADIUS * easedProgress);

        int segmentCount = wheelSlots.size();
        float angleStep = (float) (2 * Math.PI / segmentCount);
        float startAngle = -(float) Math.PI / 2;

        int highlighted = getHighlightedSlot(Minecraft.getInstance(), mouseX, mouseY);

        // Draw subtle center glow
        int glowRadius = 60;
        for (int r = glowRadius; r > 0; r -= 4) {
            float alpha = 0.05f * (1.0f - (float) r / glowRadius);
            int color = (int) (alpha * 255) << 24 | 0x3FC8FF;
            g.fill(centerX - r, centerY - r, centerX + r, centerY + r, color);
        }

        for (int i = 0; i < segmentCount; i++) {
            float angle = startAngle + i * angleStep;
            int x = centerX + (int) (Math.cos(angle) * currentRadius);
            int y = centerY + (int) (Math.sin(angle) * currentRadius);

            boolean isHighlighted = (i == highlighted);

            // Draw segment background (circular)
            int bgColor = isHighlighted ? 0xE01E3A5F : 0xC00A1428;
            int borderColor = isHighlighted ? 0xFF6FD8FF : 0xFF3FC8FF;

            // Draw filled circle for segment
            int segR = SEGMENT_RADIUS;
            for (int dx = -segR; dx <= segR; dx++) {
                int dyMax = (int) Math.sqrt(segR * segR - dx * dx);
                g.fill(x + dx, y - dyMax, x + dx + 1, y + dyMax, bgColor);
            }

            // Draw border circle
            for (int dx = -segR; dx <= segR; dx++) {
                int dyMax = (int) Math.sqrt(segR * segR - dx * dx);
                if (dyMax > 0) {
                    g.fill(x + dx, y - dyMax, x + dx + 1, y - dyMax + 1, borderColor);
                    g.fill(x + dx, y + dyMax - 1, x + dx + 1, y + dyMax, borderColor);
                }
            }
            for (int dy = -segR + 1; dy < segR; dy++) {
                int dxMax = (int) Math.sqrt(segR * segR - dy * dy);
                g.fill(x - dxMax, y + dy, x - dxMax + 1, y + dy + 1, borderColor);
                g.fill(x + dxMax - 1, y + dy, x + dxMax, y + dy + 1, borderColor);
            }

            // Draw ability name
            var font = Minecraft.getInstance().font;
            ProgressData.Slot slot = wheelSlots.get(i);
            ResourceLocation abilityId = slot.id();
            Ability ability = dev.lucid.lotm.core.LotmRegistries.ABILITY_REGISTRY != null 
                    ? dev.lucid.lotm.core.LotmRegistries.ABILITY_REGISTRY.get(abilityId) : null;
            String label = ability != null ? Component.translatable(ability.nameKey()).getString() : abilityId.getPath();
            
            int labelX = x - font.width(label) / 2;
            int labelY = y - 4;
            g.drawString(font, label, labelX, labelY, isHighlighted ? 0xFFFFFFFF : 0xFFD8F4FF, false);

            // Draw slot number
            String numLabel = String.valueOf(i + 1);
            int numX = x - font.width(numLabel) / 2;
            int numY = y + 8;
            g.drawString(font, numLabel, numX, numY, isHighlighted ? 0xFF6FD8FF : 0xFF80A0C0, false);
        }

        // Draw connecting lines from center to segments (subtle)
        for (int i = 0; i < segmentCount; i++) {
            float angle = startAngle + i * angleStep;
            int x = centerX + (int) (Math.cos(angle) * currentRadius);
            int y = centerY + (int) (Math.sin(angle) * currentRadius);
            // Just draw a subtle line
            g.fill(centerX - 1, centerY - 1, centerX + 1, centerY + 1, 0x403FC8FF);
        }

        // Draw center hint
        var font = Minecraft.getInstance().font;
        String hint = Component.translatable("screen.lotm.wheel.hint").getString();
        int hintX = centerX - font.width(hint) / 2;
        int hintY = centerY + SEGMENT_RADIUS + 20;
        g.drawString(font, hint, hintX, hintY, 0x80A0A0A0, false);
    }

    private int getHighlightedSlot(Minecraft mc, double mouseX, double mouseY) {
        ProgressData progress = mc.player.getData(PlayerStateProvider.progressType());
        var wheelSlots = progress.wheelSlots();

        if (wheelSlots.isEmpty()) return -1;

        int centerX = width / 2;
        int centerY = height / 2;

        double dx = mouseX - centerX;
        double dy = mouseY - centerY;
        double dist = Math.sqrt(dx * dx + dy * dy);

        if (dist < 30) return -1; // Dead zone in center

        float angle = (float) Math.atan2(dy, dx);
        if (angle < 0) angle += 2 * (float) Math.PI;

        float startAngle = (float) (3 * Math.PI / 2); // -PI/2 normalized
        float relativeAngle = angle - startAngle;
        if (relativeAngle < 0) relativeAngle += 2 * (float) Math.PI;

        float angleStep = (float) (2 * Math.PI / wheelSlots.size());
        int index = (int) (relativeAngle / angleStep);

        return Mth.clamp(index, 0, wheelSlots.size() - 1);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}