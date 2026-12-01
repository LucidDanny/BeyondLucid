package dev.lucid.lotm.client.ui.page;

import dev.lucid.lotm.client.ui.CharacterDossierScreen;
import dev.lucid.lotm.client.ui.theme.LotmUiPalette;
import dev.lucid.lotm.client.ui.theme.LotmUiStyle;
import dev.lucid.lotm.core.LotmRegistries;
import dev.lucid.lotm.state.PlayerState;
import dev.lucid.lotm.state.PlayerStateProvider;
import dev.lucid.lotm.state.ProgressData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

import java.util.Collections;
import java.util.List;

/**
 * Progression page — digestion, advancement requirements, mastery summary.
 */
public class ProgressionPage implements Page {
    private final CharacterDossierScreen screen;
    private final List<AbstractWidget> widgets = Collections.emptyList();

    public ProgressionPage(CharacterDossierScreen screen) {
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

        g.drawString(font, Component.translatable("screen.lotm.dossier.progression").getString(), x, y, LotmUiPalette.GOLD, false);
        y += 24;

        if (!state.isBeyonder()) {
            g.drawString(font, Component.translatable("screen.lotm.dossier.progression.locked").getString(), x, y, LotmUiPalette.MUTED, false);
            return;
        }

        // Current sequence info
        LotmUiStyle.drawCard(g, x, y, w, 80);
        int tx = x + 16;
        int ty = y + 12;

        g.drawString(font, Component.translatable("screen.lotm.dossier.current_sequence", state.sequence()).getString(), tx, ty, LotmUiPalette.GOLD, false);
        ty += 18;

        g.drawString(font, Component.translatable("screen.lotm.dossier.pathway", state.pathway().getPath()).getString(), tx, ty, LotmUiPalette.IVORY, false);
        ty += 14;

        // Digestion bar
        int digPercent = (int) state.digestion();
        int barW = w - 32;
        LotmUiStyle.drawProgressBar(g, tx, ty, barW, 14, digPercent / 100.0f, LotmUiPalette.GOLD, LotmUiPalette.PANEL_INSET);
        String digText = Component.translatable("screen.lotm.dossier.digestion_progress", digPercent).getString();
        g.drawString(font, digText, tx + (barW - font.width(digText)) / 2, ty - 2, LotmUiPalette.IVORY, true);
        ty += 22;

        // Advancement status
        String nextSeq = Component.translatable("sequence.lotm." + (state.sequence() - 1)).getString();
        g.drawString(font, Component.translatable("screen.lotm.dossier.next_sequence", nextSeq).getString(), tx, ty, LotmUiPalette.VIOLET, false);
        ty += 14;

        // Requirements (placeholder)
        g.drawString(font, Component.translatable("screen.lotm.dossier.requirements").getString(), tx, ty, LotmUiPalette.MUTED, false);
        ty += 14;

        String[] reqs = {
                "• " + Component.translatable("screen.lotm.dossier.req.potion").getString(),
                "• " + Component.translatable("screen.lotm.dossier.req.digestion_100").getString(),
                "• " + Component.translatable("screen.lotm.dossier.req.characteristic").getString(),
                "• " + Component.translatable("screen.lotm.dossier.req.ritual").getString()
        };

        for (String req : reqs) {
            boolean met = req.contains("digestion_100") ? digPercent >= 100 : false;
            int color = met ? LotmUiPalette.HEALTHY : LotmUiPalette.MUTED;
            g.drawString(font, req, tx + 8, ty, color, false);
            ty += 12;
        }

        // Mastery summary
        y += 96;
        g.drawString(font, Component.translatable("screen.lotm.dossier.mastery_summary").getString(), x, y, LotmUiPalette.GOLD, false);
        y += 18;

        if (LotmRegistries.ABILITY_REGISTRY != null) {
            int count = 0;
            for (dev.lucid.lotm.ability.Ability ability : LotmRegistries.ABILITY_REGISTRY) {
                int masteryPoints = state.mastery().getOrDefault(ability.id(), 0);
                if (masteryPoints > 0) {
                    int level = PlayerState.masteryLevel(masteryPoints);
                    g.drawString(font, Component.translatable("screen.lotm.dossier.mastery_entry",
                            Component.translatable(ability.nameKey()).getString(), level, masteryPoints).getString(),
                            x + 8, y, LotmUiPalette.IVORY, false);
                    y += 14;
                    count++;
                }
            }
            if (count == 0) {
                g.drawString(font, Component.translatable("screen.lotm.dossier.no_mastery").getString(), x + 8, y, LotmUiPalette.MUTED, false);
            }
        }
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