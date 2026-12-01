package dev.lucid.lotm.client.ui.page;

import dev.lucid.lotm.client.ui.CharacterDossierScreen;
import dev.lucid.lotm.client.ui.theme.LotmUiPalette;
import dev.lucid.lotm.client.ui.theme.LotmUiStyle;
import dev.lucid.lotm.core.LotmConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

import java.util.Collections;
import java.util.List;

/**
 * Settings page — client-side display/accessibility options.
 * Server-authoritative settings shown read-only with config path.
 */
public class SettingsPage implements Page {
    private final CharacterDossierScreen screen;
    private final List<AbstractWidget> widgets = Collections.emptyList();

    public SettingsPage(CharacterDossierScreen screen) {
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

        g.drawString(font, Component.translatable("screen.lotm.dossier.settings").getString(), x, y, LotmUiPalette.GOLD, false);
        y += 24;

        // Client settings section
        LotmUiStyle.drawCard(g, x, y, w, 120);

        int tx = x + 16;
        int ty = y + 12;
        g.drawString(font, Component.translatable("screen.lotm.settings.client_section").getString(), tx, ty, LotmUiPalette.GOLD, false);
        ty += 18;

        // Placeholder client settings (read-only for now)
        g.drawString(font, Component.translatable("screen.lotm.settings.reduced_motion", "OFF").getString(), tx, ty, LotmUiPalette.IVORY, false);
        ty += 14;
        g.drawString(font, Component.translatable("screen.lotm.settings.high_contrast", "OFF").getString(), tx, ty, LotmUiPalette.IVORY, false);
        ty += 14;
        g.drawString(font, Component.translatable("screen.lotm.settings.text_scale", "100%").getString(), tx, ty, LotmUiPalette.IVORY, false);
        ty += 14;
        g.drawString(font, Component.translatable("screen.lotm.settings.hud_scale", "100%").getString(), tx, ty, LotmUiPalette.IVORY, false);
        ty += 14;

        // Server-authoritative settings (read-only)
        y += 140;
        LotmUiStyle.drawCard(g, x, y, w, 140);

        tx = x + 16;
        ty = y + 12;
        g.drawString(font, Component.translatable("screen.lotm.settings.server_section").getString(), tx, ty, LotmUiPalette.GOLD, false);
        ty += 18;

        // Madness
        String madnessState = LotmConfig.ENABLE_MADNESS.get() ? "ON" : "OFF";
        g.drawString(font, Component.translatable("screen.lotm.settings.madness", madnessState).getString(), tx, ty, LotmUiPalette.IVORY, false);
        ty += 14;
        g.drawString(font, Component.translatable("screen.lotm.settings.config_path", "lotm-common.toml > enableMadness").getString(), tx + 8, ty, LotmUiPalette.DIM, false);
        ty += 14;

        // Spirituality Regen
        g.drawString(font, Component.translatable("screen.lotm.settings.spirit_regen", String.format("%.1f/s", LotmConfig.SPIRITUALITY_REGEN.get())).getString(), tx, ty, LotmUiPalette.IVORY, false);
        ty += 14;
        g.drawString(font, Component.translatable("screen.lotm.settings.config_path", "lotm-common.toml > spiritualityRegen").getString(), tx + 8, ty, LotmUiPalette.DIM, false);
        ty += 14;

        // Particle Budget
        g.drawString(font, Component.translatable("screen.lotm.settings.particle_budget", LotmConfig.PARTICLE_BUDGET.get()).getString(), tx, ty, LotmUiPalette.IVORY, false);
        ty += 14;
        g.drawString(font, Component.translatable("screen.lotm.settings.config_path", "lotm-common.toml > particleBudget").getString(), tx + 8, ty, LotmUiPalette.DIM, false);
        ty += 14;

        // Note
        ty += 6;
        g.drawString(font, Component.translatable("screen.lotm.settings.server_note").getString(), tx, ty, LotmUiPalette.MUTED, false);
    }

    @Override
    public List<AbstractWidget> getWidgets() {
        return Collections.emptyList();
    }

    @Override
    public CharacterDossierScreen getScreen() {
        return screen;
    }
}