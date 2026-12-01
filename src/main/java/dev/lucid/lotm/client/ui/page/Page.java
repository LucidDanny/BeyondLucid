package dev.lucid.lotm.client.ui.page;

import dev.lucid.lotm.client.ui.CharacterDossierScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;

import java.util.List;

/**
 * Base interface for dossier pages.
 */
public interface Page {
    /** Initialize page widgets and state. Called when page becomes active. */
    void init();

    /** Render the page content. */
    void render(GuiGraphics g, int mouseX, int mouseY, float partialTick);

    /** Get all widgets belonging to this page for registration/cleanup. */
    List<AbstractWidget> getWidgets();

    /** Get the parent screen for layout access. */
    CharacterDossierScreen getScreen();

    /** Handle mouse scroll for scrollable pages. */
    default boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        return false;
    }

    /** Handle mouse click for interactive pages. */
    default boolean mouseClicked(double mouseX, double mouseY, int button) {
        return false;
    }
}