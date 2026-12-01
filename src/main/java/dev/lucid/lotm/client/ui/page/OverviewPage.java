package dev.lucid.lotm.client.ui.page;

import dev.lucid.lotm.client.ui.CharacterDossierScreen;
import dev.lucid.lotm.client.ui.theme.LotmUiPalette;
import dev.lucid.lotm.client.ui.theme.LotmUiStyle;
import dev.lucid.lotm.state.PlayerState;
import dev.lucid.lotm.state.PlayerStateProvider;
import dev.lucid.lotm.state.ProgressData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.Collections;
import java.util.List;

/**
 * Overview page — compact character sheet.
 */
public class OverviewPage implements Page {
    private final CharacterDossierScreen screen;
    private final List<AbstractWidget> widgets = Collections.emptyList();

    public OverviewPage(CharacterDossierScreen screen) {
        this.screen = screen;
    }

    @Override
    public void init() {}

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (Minecraft.getInstance().player == null) return;

        int x = screen.getContentX() + screen.getNavWidth() + 16;
        int y = screen.getContentY() + 12;
        int w = screen.getContentW() - screen.getNavWidth() - 32;
        var font = Minecraft.getInstance().font;

        Minecraft mc = Minecraft.getInstance();
        PlayerState state = mc.player.getData(PlayerStateProvider.type());
        ProgressData progress = mc.player.getData(dev.lucid.lotm.state.PlayerStateProvider.progressType());

        // Identity block
        drawIdentityBlock(g, x, y, w, state);
        y += 72;

        // Primary resources
        drawResourceBars(g, x, y, w, state);
        y += 60;

        // Progression block
        drawProgressionBlock(g, x, y, w, state, progress);
        y += 60;

        // Loadout strip
        drawLoadoutStrip(g, x, y, w, progress);
        y += 40;

        // Active scenario
        if (progress.hasScenario()) {
            drawActiveScenario(g, x, y, w, progress);
        }
    }

    private void drawIdentityBlock(GuiGraphics g, int x, int y, int w, PlayerState state) {
        var font = Minecraft.getInstance().font;

        // Panel
        LotmUiStyle.drawCard(g, x, y, w, 64);

        // Pathway seal (placeholder)
        int sealSize = 48;
        int sealX = x + 8;
        int sealY = y + 8;
        g.fill(sealX, sealY, sealX + sealSize, sealY + sealSize, LotmUiPalette.PANEL_INSET);
        g.fill(sealX, sealY, sealX + sealSize, sealY + 1, LotmUiPalette.GOLD);
        g.fill(sealX + sealSize - 1, sealY, sealX + sealSize, sealY + sealSize, LotmUiPalette.GOLD);

        // Identity text
        int textX = sealX + sealSize + 16;
        int textY = sealY + 4;

        if (state.isBeyonder()) {
            String pathwayName = Component.translatable("pathway.lotm." + state.pathway().getPath()).getString();
            String seqName = Component.translatable("sequence.lotm." + state.sequence()).getString();
            g.drawString(font, Component.translatable("screen.lotm.dossier.pathway", pathwayName).getString(), textX, textY, LotmUiPalette.GOLD, false);
            textY += 14;
            g.drawString(font, Component.translatable("screen.lotm.dossier.sequence", seqName).getString(), textX, textY, LotmUiPalette.IVORY, false);
            textY += 14;
            g.drawString(font, Component.translatable("screen.lotm.dossier.beyonder").getString(), textX, textY, LotmUiPalette.VIOLET, false);
        } else {
            g.drawString(font, Component.translatable("screen.lotm.dossier.not_beyonder").getString(), textX, textY, LotmUiPalette.MUTED, false);
        }
    }

    private void drawResourceBars(GuiGraphics g, int x, int y, int w, PlayerState state) {
        int barH = 18;
        int gap = 8;
        int barW = w / 3 - gap;

        // Spirituality
        LotmUiStyle.drawResourceBar(g, Minecraft.getInstance().font, x, y, barW, barH,
                "SPIRIT", (int) state.spirituality(), (int) state.maxSpirituality(),
                LotmUiPalette.SPIRIT, LotmUiPalette.PANEL_INSET);

        // Digestion
        int digX = x + barW + gap;
        LotmUiStyle.drawResourceBar(g, Minecraft.getInstance().font, digX, y, barW, barH,
                "DIGESTION", (int) state.digestion(), 100,
                LotmUiPalette.GOLD, LotmUiPalette.PANEL_INSET);

        // Madness
        int madX = digX + barW + gap;
        int madColor = state.madness() >= 80 ? LotmUiPalette.CRIMSON
                : state.madness() >= 50 ? LotmUiPalette.WARNING : LotmUiPalette.HEALTHY;
        LotmUiStyle.drawResourceBar(g, Minecraft.getInstance().font, madX, y, barW, barH,
                "MADNESS", (int) state.madness(), 100,
                madColor, LotmUiPalette.PANEL_INSET);

        // Madness warning
        if (state.isLostControl()) {
            String warn = Component.translatable("screen.lotm.dossier.lost_control").getString();
            int warnX = x + (w - Minecraft.getInstance().font.width(warn)) / 2;
            g.drawString(Minecraft.getInstance().font, warn, warnX, y + barH + 4, LotmUiPalette.CRIMSON, false);
        }
    }

    private void drawProgressionBlock(GuiGraphics g, int x, int y, int w, PlayerState state, ProgressData progress) {
        var font = Minecraft.getInstance().font;

        LotmUiStyle.drawCard(g, x, y, w, 56);

        int textX = x + 12;
        int textY = y + 8;

        g.drawString(font, Component.translatable("screen.lotm.dossier.progression").getString(), textX, textY, LotmUiPalette.GOLD, false);
        textY += 16;

        if (state.isBeyonder()) {
            g.drawString(font, Component.translatable("screen.lotm.dossier.current_sequence", state.sequence()).getString(), textX, textY, LotmUiPalette.IVORY, false);
            textY += 14;

            // Digestion progress bar
            int barW = w - 24;
            int digPercent = (int) state.digestion();
            LotmUiStyle.drawProgressBar(g, textX, textY, barW, 10, digPercent / 100.0f, LotmUiPalette.GOLD, LotmUiPalette.PANEL_INSET);
            String digText = Component.translatable("screen.lotm.dossier.digestion_progress", digPercent).getString();
            int digTextX = textX + (barW - font.width(digText)) / 2;
            g.drawString(font, digText, digTextX, textY - 2, LotmUiPalette.IVORY, true);
        } else {
            g.drawString(font, Component.translatable("screen.lotm.dossier.no_progression").getString(), textX, textY, LotmUiPalette.MUTED, false);
        }
    }

    private void drawLoadoutStrip(GuiGraphics g, int x, int y, int w, ProgressData progress) {
        var font = Minecraft.getInstance().font;

        g.drawString(font, Component.translatable("screen.lotm.dossier.loadout").getString(), x, y, LotmUiPalette.GOLD, false);
        y += 16;

        int slotSize = 32;
        int gap = 6;
        var slots = progress.wheelSlots();
        int totalW = slots.size() * slotSize + (slots.size() - 1) * gap;
        int startX = x + (w - totalW) / 2;

        for (int i = 0; i < slots.size(); i++) {
            int sx = startX + i * (slotSize + gap);
            int sy = y;

            // Slot background
            g.fill(sx, sy, sx + slotSize, sy + slotSize, LotmUiPalette.PANEL_INSET);
            g.fill(sx, sy, sx + slotSize, sy + 1, LotmUiPalette.BORDER);
            g.fill(sx, sy + slotSize - 1, sx + slotSize, sy + slotSize, LotmUiPalette.BORDER);
            g.fill(sx, sy, sx + 1, sy + slotSize, LotmUiPalette.BORDER);
            g.fill(sx + slotSize - 1, sy, sx + slotSize, sy + slotSize, LotmUiPalette.BORDER);

            // Key hint
            String keyHint = switch (i) {
                case 0 -> "Z";
                case 1 -> "X";
                case 2 -> "C";
                default -> "R";
            };
            g.drawString(font, keyHint, sx + 4, sy + 2, LotmUiPalette.MUTED, false);

            // Ability icon/name
            if (!ProgressData.NONE.equals(slots.get(i).id())) {
                dev.lucid.lotm.ability.Ability ability = dev.lucid.lotm.core.LotmRegistries.ABILITY_REGISTRY != null
                        ? dev.lucid.lotm.core.LotmRegistries.ABILITY_REGISTRY.get(slots.get(i).id()) : null;
                if (ability != null) {
                    String name = Component.translatable(ability.nameKey()).getString();
                    if (name.length() > 10) name = name.substring(0, 8) + "..";
                    g.drawString(font, name, sx + (slotSize - font.width(name)) / 2, sy + 16, LotmUiPalette.IVORY, false);
                }
            }
        }
    }

    private void drawActiveScenario(GuiGraphics g, int x, int y, int w, ProgressData progress) {
        var font = Minecraft.getInstance().font;

        LotmUiStyle.drawCard(g, x, y, w, 40);

        int textX = x + 12;
        int textY = y + 8;

        dev.lucid.lotm.scenario.ScenarioDefinition def = null;
        if (dev.lucid.lotm.core.LotmRegistries.SCENARIO_REGISTRY != null) {
            def = dev.lucid.lotm.core.LotmRegistries.SCENARIO_REGISTRY.get(progress.activeScenario());
        }

        String name = def != null ? Component.translatable(def.nameKey()).getString() : progress.activeScenario().toString();
        g.drawString(font, Component.translatable("screen.lotm.dossier.scenario_active", name).getString(), textX, textY, LotmUiPalette.GOLD, false);
        textY += 14;

        if (def != null) {
            g.drawString(font, Component.translatable("screen.lotm.dossier.objective", Component.translatable(def.objectiveKey()).getString()).getString(), textX, textY, LotmUiPalette.IVORY, false);
            textY += 12;
        }

        int sec = progress.scenarioTicksLeft() / 20;
        String timeStr = progress.scenarioCompleted()
                ? Component.translatable("screen.lotm.dossier.complete").getString()
                : Component.translatable("screen.lotm.dossier.time_left", sec).getString();
        g.drawString(font, Component.translatable("screen.lotm.dossier.time", timeStr).getString(), textX, textY,
                progress.scenarioCompleted() ? LotmUiPalette.HEALTHY : LotmUiPalette.WARNING, false);
    }

    @Override
    public List<AbstractWidget> getWidgets() {
        return widgets;
    }

    @Override
    public CharacterDossierScreen getScreen() {
        return screen;
    }
}