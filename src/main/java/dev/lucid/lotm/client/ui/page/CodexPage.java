package dev.lucid.lotm.client.ui.page;

import dev.lucid.lotm.client.ui.CharacterDossierScreen;
import dev.lucid.lotm.client.ui.theme.LotmUiPalette;
import dev.lucid.lotm.client.ui.theme.LotmUiStyle;
import dev.lucid.lotm.state.PlayerState;
import dev.lucid.lotm.state.PlayerStateProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

import java.util.Collections;
import java.util.List;

/**
 * Codex page — pathway/sequence entries from Patchouli/data registries.
 */
public class CodexPage implements Page {
    private final CharacterDossierScreen screen;
    private final List<AbstractWidget> widgets = Collections.emptyList();

    public CodexPage(CharacterDossierScreen screen) {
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

        g.drawString(font, Component.translatable("screen.lotm.dossier.codex").getString(), x, y, LotmUiPalette.GOLD, false);
        y += 24;

        if (!state.isBeyonder()) {
            g.drawString(font, Component.translatable("screen.lotm.dossier.codex.locked").getString(), x, y, LotmUiPalette.MUTED, false);
            return;
        }

        // Pathway entry
        LotmUiStyle.drawCard(g, x, y, w, 80);
        int tx = x + 16;
        int ty = y + 12;

        g.drawString(font, Component.translatable("screen.lotm.dossier.codex.pathway",
                Component.translatable("pathway.lotm." + state.pathway().getPath()).getString()).getString(), tx, ty, LotmUiPalette.GOLD, false);
        ty += 18;

        g.drawString(font, Component.translatable("screen.lotm.dossier.codex.sequence",
                Component.translatable("sequence.lotm." + state.sequence()).getString()).getString(), tx, ty, LotmUiPalette.IVORY, false);
        ty += 14;

        // Known abilities for this sequence (placeholder)
        g.drawString(font, Component.translatable("screen.lotm.dossier.codex.known_abilities").getString(), tx, ty, LotmUiPalette.MUTED, false);
        ty += 14;

        // Placeholder list
        String[] known = {
                "Spirit Vision (Active)",
                "—"
        };
        for (String k : known) {
            g.drawString(font, "• " + k, tx + 8, ty, LotmUiPalette.IVORY, false);
            ty += 12;
        }

        // Locked sequences
        y += 96;
        g.drawString(font, Component.translatable("screen.lotm.dossier.codex.locked_sequences").getString(), x, y, LotmUiPalette.GOLD, false);
        y += 18;

        for (int seq = 8; seq >= 1; seq--) {
            if (seq == state.sequence()) continue;
            String seqName = Component.translatable("sequence.lotm." + seq).getString();
            String lock = Component.translatable("screen.lotm.dossier.codex.locked", seqName).getString();
            g.drawString(font, "• " + lock, x + 8, y, LotmUiPalette.DIM, false);
            y += 12;
        }

        // Patchouli hint
        y += 12;
        g.drawString(font, Component.translatable("screen.lotm.dossier.codex.patchouli_hint").getString(), x, y, LotmUiPalette.MUTED, false);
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