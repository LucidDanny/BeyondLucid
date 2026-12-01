package dev.lucid.lotm.client.ui.tabs;

import dev.lucid.lotm.client.ui.LotmMenuScreen;
import dev.lucid.lotm.core.LotmRegistries;
import dev.lucid.lotm.state.PlayerStateProvider;
import dev.lucid.lotm.scenario.ScenarioDefinition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import dev.lucid.lotm.state.ProgressData;

public class ScenariosTab implements MenuTab {
    @Override
    public void render(LotmMenuScreen screen, GuiGraphics g, int mouseX, int mouseY, int contentStartY, float partialTick) {
        int x = screen.panelX + 10;
        int y = contentStartY + 4;
        if (Minecraft.getInstance().player == null) return;
        ProgressData progress = Minecraft.getInstance().player.getData(PlayerStateProvider.progressType());
        var font = Minecraft.getInstance().font;

        g.drawString(font, Component.translatable("screen.lotm.scenarios.header"), x, y, 0xFFD8F4FF, false);
        y += 18;

        if (!progress.hasScenario()) {
            g.drawString(font, Component.translatable("screen.lotm.scenarios.none"), x, y, 0xFFA0A0A0, false);
            return;
        }

        ScenarioDefinition def = null;
        if (LotmRegistries.SCENARIO_REGISTRY != null) {
            def = LotmRegistries.SCENARIO_REGISTRY.get(progress.activeScenario());
        }

        String name = def != null ? def.nameKey() : progress.activeScenario().toString();
        g.drawString(font, Component.translatable("screen.lotm.scenarios.active", Component.translatable(name).getString()), x, y, 0xFFD8F4FF, false);
        y += 14;

        if (def != null) {
            g.drawString(font, Component.translatable("screen.lotm.scenarios.objective", Component.translatable(def.objectiveKey()).getString()), x + 10, y, 0xFFA0E0FF, false);
            y += 12;
        }

        int sec = progress.scenarioTicksLeft() / 20;
        String timeStr = progress.scenarioCompleted()
                ? Component.translatable("screen.lotm.scenarios.complete").getString()
                : Component.translatable("screen.lotm.scenarios.time_left", sec).getString();
        g.drawString(font, Component.translatable("screen.lotm.scenarios.time", timeStr), x + 10, y, progress.scenarioCompleted() ? 0xFF60FF60 : 0xFFFFD070, false);
    }
}