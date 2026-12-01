package dev.lucid.lotm.client.ui.page;

import dev.lucid.lotm.client.ui.CharacterDossierScreen;
import dev.lucid.lotm.client.ui.theme.LotmUiPalette;
import dev.lucid.lotm.client.ui.theme.LotmUiStyle;
import dev.lucid.lotm.state.PlayerStateProvider;
import dev.lucid.lotm.state.ProgressData;
import dev.lucid.lotm.title.TitleRegistry;
import dev.lucid.lotm.title.TitleDefinition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Titles page — earned titles and their effects.
 */
public class TitlesPage implements Page {
    private final CharacterDossierScreen screen;
    private final List<AbstractWidget> widgets = Collections.emptyList();

    // Static map of known titles for lookup
    private static final Map<ResourceLocation, TitleDefinition> KNOWN_TITLES = new HashMap<>();

    static {
        KNOWN_TITLES.put(TitleRegistry.SEER.getId(), TitleRegistry.SEER.get());
        KNOWN_TITLES.put(TitleRegistry.FIRST_VISION.getId(), TitleRegistry.FIRST_VISION.get());
        KNOWN_TITLES.put(TitleRegistry.ROLE_ACTOR.getId(), TitleRegistry.ROLE_ACTOR.get());
    }

    public TitlesPage(CharacterDossierScreen screen) {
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

        g.drawString(font, Component.translatable("screen.lotm.dossier.titles").getString(), x, y, LotmUiPalette.GOLD, false);
        y += 24;

        if (progress.titles().isEmpty()) {
            g.drawString(font, Component.translatable("screen.lotm.dossier.titles.none").getString(), x, y, LotmUiPalette.MUTED, false);
            return;
        }

        // Earned titles
        for (ResourceLocation id : progress.titles()) {
            TitleDefinition def = KNOWN_TITLES.get(id);
            String name = def != null ? def.nameKey() : "title.lotm." + id.getPath() + ".name";
            String desc = def != null ? def.descKey() : "title.lotm." + id.getPath() + ".desc";

            LotmUiStyle.drawCard(g, x, y, w, 48);

            int tx = x + 16;
            int ty = y + 8;

            g.drawString(font, Component.translatable(name).getString(), tx, ty, LotmUiPalette.GOLD, false);
            ty += 14;
            g.drawString(font, Component.translatable(desc).getString(), tx, ty, LotmUiPalette.IVORY, false);
            ty += 12;
            g.drawString(font, Component.translatable("screen.lotm.dossier.title.earned").getString(), tx, ty, LotmUiPalette.MUTED, false);

            y += 56;
        }

        // Undiscovered count
        int totalKnown = KNOWN_TITLES.size();
        int earned = progress.titles().size();
        g.drawString(font, Component.translatable("screen.lotm.dossier.titles.total", earned, totalKnown).getString(), x, y + 8, LotmUiPalette.MUTED, false);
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