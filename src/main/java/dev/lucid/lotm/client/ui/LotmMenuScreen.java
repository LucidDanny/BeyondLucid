package dev.lucid.lotm.client.ui;

import dev.lucid.lotm.client.ui.tabs.AbilitiesTab;
import dev.lucid.lotm.client.ui.tabs.CodexTab;
import dev.lucid.lotm.client.ui.tabs.MenuTab;
import dev.lucid.lotm.client.ui.tabs.ScenariosTab;
import dev.lucid.lotm.client.ui.tabs.SettingsTab;
import dev.lucid.lotm.client.ui.tabs.StatusTab;
import dev.lucid.lotm.client.ui.tabs.TitlesTab;
import dev.lucid.lotm.client.ui.widgets.SystemButton;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class LotmMenuScreen extends SystemPanelScreen {
    public enum Tab {
        STATUS, ABILITIES, TITLES, SCENARIOS, CODEX, SETTINGS
    }

    private Tab activeTab = Tab.STATUS;
    private final List<SystemButton> tabButtons = new ArrayList<>();
    private int tabAreaY;
    private int contentStartY;

    // Persistent tab instances
    private final StatusTab statusTab = new StatusTab();
    private final AbilitiesTab abilitiesTab = new AbilitiesTab();
    private final TitlesTab titlesTab = new TitlesTab();
    private final ScenariosTab scenariosTab = new ScenariosTab();
    private final CodexTab codexTab = new CodexTab();
    private final SettingsTab settingsTab = new SettingsTab();

    public LotmMenuScreen() {
        this(Tab.STATUS);
    }

    public LotmMenuScreen(Tab initialTab) {
        super(Component.translatable("screen.lotm.menu"));
        this.activeTab = initialTab;
    }

    public int getContentStartY() {
        return contentStartY;
    }

    public void addTabWidget(AbstractWidget widget) {
        addRenderableWidget(widget);
    }

    @Override
    protected void init() {
        super.init();
        tabButtons.clear();
        // Tab bar inside panel, just below header (panelY + 22)
        tabAreaY = panelY + 22;
        contentStartY = tabAreaY + 24;

        Tab[] tabs = Tab.values();
        int tabWidth = 72;
        int tabHeight = 20;
        int startX = panelX + (panelW - tabs.length * tabWidth) / 2;

        for (int i = 0; i < tabs.length; i++) {
            final Tab tab = tabs[i];
            int x = startX + i * tabWidth;
            SystemButton btn = new SystemButton(x, tabAreaY, tabWidth, tabHeight,
                    Component.translatable("screen.lotm.tab." + tab.name().toLowerCase()),
                    () -> switchTab(tab));
            tabButtons.add(btn);
            addRenderableWidget(btn);
        }

        // Initialize the active tab's widgets
        getTabInstance(activeTab).init(this);
    }

    private void switchTab(Tab tab) {
        this.activeTab = tab;
        init();
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // Highlight active tab
        for (SystemButton btn : tabButtons) {
            String tabName = Component.translatable("screen.lotm.tab." + activeTab.name().toLowerCase()).getString();
            btn.active = !btn.getMessage().getString().equals(tabName);
        }

        MenuTab tab = getTabInstance(activeTab);
        if (tab != null) {
            tab.render(this, g, mouseX, mouseY, contentStartY, partialTick);
        }
    }

    private MenuTab getTabInstance(Tab tab) {
        return switch (tab) {
            case STATUS -> statusTab;
            case ABILITIES -> abilitiesTab;
            case TITLES -> titlesTab;
            case SCENARIOS -> scenariosTab;
            case CODEX -> codexTab;
            case SETTINGS -> settingsTab;
        };
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
    }
}