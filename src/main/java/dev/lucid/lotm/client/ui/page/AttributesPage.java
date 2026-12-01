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
 * Attributes page — resistances and derived values.
 */
public class AttributesPage implements Page {
    private final CharacterDossierScreen screen;
    private final List<AbstractWidget> widgets = Collections.emptyList();

    public AttributesPage(CharacterDossierScreen screen) {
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

        g.drawString(font, Component.translatable("screen.lotm.dossier.attributes").getString(), x, y, LotmUiPalette.GOLD, false);
        y += 20;

        if (!state.isBeyonder()) {
            g.drawString(font, Component.translatable("screen.lotm.dossier.attributes.locked").getString(), x, y, LotmUiPalette.MUTED, false);
            return;
        }

        // Resistance grid
        int cardW = (w - 16) / 2;
        int cardH = 56;
        int col = 0;
        int row = 0;

        // Placeholder resistance entries
        String[][] resistances = {
                {"Physical", "45%", "Resistance"},
                {"Fire", "20%", "Resistance"},
                {"Cold", "10%", "Resistance"},
                {"Lightning", "0%", "Resistance"},
                {"Spirit", "60%", "Resistance"},
                {"Corruption", "15%", "Resistance"},
                {"Madness", "30%", "Resistance"},
                {"Control", "25%", "Resistance"}
        };

        for (String[] res : resistances) {
            int cx = x + col * (cardW + 16);
            int cy = y + row * (cardH + 12);

            LotmUiStyle.drawCard(g, cx, cy, cardW, cardH);

            int tx = cx + 12;
            int ty = cy + 8;
            g.drawString(font, res[0], tx, ty, LotmUiPalette.IVORY, false);
            ty += 14;
            g.drawString(font, res[1], tx, ty, LotmUiPalette.GOLD, false);
            ty += 12;
            g.drawString(font, res[2], tx, ty, LotmUiPalette.MUTED, false);

            col++;
            if (col >= 2) {
                col = 0;
                row++;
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