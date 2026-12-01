package dev.lucid.lotm.client.ui.page;

import dev.lucid.lotm.client.ui.CharacterDossierScreen;
import dev.lucid.lotm.client.ui.theme.LotmUiPalette;
import dev.lucid.lotm.client.ui.theme.LotmUiStyle;
import dev.lucid.lotm.core.LotmRegistries;
import dev.lucid.lotm.state.PlayerStateProvider;
import dev.lucid.lotm.state.ProgressData;
import dev.lucid.lotm.scenario.ScenarioDefinition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

import java.util.Collections;
import java.util.List;

/**
 * Scenarios page — active scenario, history, objectives.
 */
public class ScenariosPage implements Page {
    private final CharacterDossierScreen screen;
    private final List<AbstractWidget> widgets = Collections.emptyList();

    public ScenariosPage(CharacterDossierScreen screen) {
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
        ProgressData progress = mc.player.getData(dev.lucid.lotm.state.PlayerStateProvider.progressType());

        g.drawString(font, Component.translatable("screen.lotm.dossier.scenarios").getString(), x, y, LotmUiPalette.GOLD, false);
        y += 24;

        if (!progress.hasScenario()) {
            g.drawString(font, Component.translatable("screen.lotm.dossier.scenarios.none").getString(), x, y, LotmUiPalette.MUTED, false);
            return;
        }

        // Active scenario card
        LotmUiStyle.drawCard(g, x, y, w, 120);

        int tx = x + 16;
        int ty = y + 12;

        ScenarioDefinition def = null;
        if (LotmRegistries.SCENARIO_REGISTRY != null) {
            def = LotmRegistries.SCENARIO_REGISTRY.get(progress.activeScenario());
        }

        String name = def != null ? Component.translatable(def.nameKey()).getString() : progress.activeScenario().toString();
        g.drawString(font, Component.translatable("screen.lotm.dossier.scenario_active", name).getString(), tx, ty, LotmUiPalette.GOLD, false);
        ty += 18;

        if (def != null) {
            g.drawString(font, Component.translatable("screen.lotm.dossier.objective").getString(), tx, ty, LotmUiPalette.MUTED, false);
            ty += 12;
            String obj = Component.translatable(def.objectiveKey()).getString();
            // Wrap objective text
            int maxW = w - 32;
            List<String> wrapped = wrapText(font, obj, maxW);
            for (String line : wrapped) {
                g.drawString(font, line, tx, ty, LotmUiPalette.IVORY, false);
                ty += 12;
            }
            ty += 6;
        }

        // Timer
        int sec = progress.scenarioTicksLeft() / 20;
        String timeStr = progress.scenarioCompleted()
                ? Component.translatable("screen.lotm.dossier.complete").getString()
                : Component.translatable("screen.lotm.dossier.time_left", sec).getString();
        g.drawString(font, Component.translatable("screen.lotm.dossier.time", timeStr).getString(), tx, ty,
                progress.scenarioCompleted() ? LotmUiPalette.HEALTHY : LotmUiPalette.WARNING, false);
        ty += 14;

        // Progress bar for time
        int barW = w - 32;
        float timeProgress = progress.scenarioCompleted() ? 1.0f : 1.0f - (float) progress.scenarioTicksLeft() / 600f; // assuming 10 min max
        LotmUiStyle.drawProgressBar(g, tx, ty, barW, 10, timeProgress,
                progress.scenarioCompleted() ? LotmUiPalette.HEALTHY : LotmUiPalette.GOLD, LotmUiPalette.PANEL_INSET);
    }

    private List<String> wrapText(net.minecraft.client.gui.Font font, String text, int maxWidth) {
        List<String> lines = new java.util.ArrayList<>();
        String[] words = text.split(" ");
        StringBuilder current = new StringBuilder();
        for (String word : words) {
            String test = current.isEmpty() ? word : current + " " + word;
            if (font.width(test) > maxWidth) {
                lines.add(current.toString());
                current = new StringBuilder(word);
            } else {
                current = new StringBuilder(test);
            }
        }
        if (!current.isEmpty()) lines.add(current.toString());
        return lines;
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