package dev.lucid.lotm.client.ui;

import dev.lucid.lotm.client.ui.page.*;
import dev.lucid.lotm.client.ui.theme.LotmUiPalette;
import dev.lucid.lotm.client.ui.theme.LotmUiStyle;
import dev.lucid.lotm.client.ui.widget.NavigationRail;
import dev.lucid.lotm.client.ui.widget.NavigationRail.NavItem;
import dev.lucid.lotm.state.PlayerState;
import dev.lucid.lotm.state.PlayerStateProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public class CharacterDossierScreen extends Screen {
    private static final int MIN_WIDTH = 320;
    private static final int MIN_HEIGHT = 240;
    private static final int NAV_WIDTH = 160;
    private static final int INSPECTOR_WIDTH = 200;
    private static final int HEADER_HEIGHT = 36;
    private static final int FOOTER_HEIGHT = 32;

    public static enum PageId {
        OVERVIEW, ATTRIBUTES, SKILLS, PROGRESSION, TITLES, SCENARIOS, CODEX, SETTINGS
    }

    private final List<AbstractWidget> persistentWidgets = new ArrayList<>();
    private final List<Page> pages = new ArrayList<>();
    private PageId activePage = PageId.OVERVIEW;
    private NavigationRail navigationRail;
    private Page activePageInstance;
    private int contentX, contentY, contentW, contentH;
    private int inspectorX, inspectorW;
    private boolean showInspector;

    public CharacterDossierScreen() {
        super(Component.translatable("screen.lotm.dossier.title"));
    }

    @Override
    protected void init() {
        super.init();
        persistentWidgets.clear();
        pages.clear();

        calculateLayout();

        // Build navigation rail
        List<NavItem> navItems = List.of(
                new NavItem(PageId.OVERVIEW, "screen.lotm.dossier.nav.overview", "lotm:textures/gui/nav/overview.png"),
                new NavItem(PageId.ATTRIBUTES, "screen.lotm.dossier.nav.attributes", "lotm:textures/gui/nav/attributes.png"),
                new NavItem(PageId.SKILLS, "screen.lotm.dossier.nav.skills", "lotm:textures/gui/nav/skills.png"),
                new NavItem(PageId.PROGRESSION, "screen.lotm.dossier.nav.progression", "lotm:textures/gui/nav/progression.png"),
                new NavItem(PageId.TITLES, "screen.lotm.dossier.nav.titles", "lotm:textures/gui/nav/titles.png"),
                new NavItem(PageId.SCENARIOS, "screen.lotm.dossier.nav.scenarios", "lotm:textures/gui/nav/scenarios.png"),
                new NavItem(PageId.CODEX, "screen.lotm.dossier.nav.codex", "lotm:textures/gui/nav/codex.png"),
                new NavItem(PageId.SETTINGS, "screen.lotm.dossier.nav.settings", "lotm:textures/gui/nav/settings.png")
        );

        navigationRail = new NavigationRail(contentX, contentY, NAV_WIDTH, contentH, navItems, this::onNavSelect);
        persistentWidgets.add(navigationRail);

        // Initialize pages
        pages.add(new OverviewPage(this));
        pages.add(new AttributesPage(this));
        pages.add(new SkillsPage(this));
        pages.add(new ProgressionPage(this));
        pages.add(new TitlesPage(this));
        pages.add(new ScenariosPage(this));
        pages.add(new CodexPage(this));
        pages.add(new SettingsPage(this));

        // Set initial page
        activePageInstance = pages.get(activePage.ordinal());
        activePageInstance.init();

        // Add page widgets to screen
        for (AbstractWidget widget : activePageInstance.getWidgets()) {
            addRenderableWidget(widget);
        }
    }

    private void calculateLayout() {
        int panelW = Math.min(900, Math.max(MIN_WIDTH, width - 40));
        int panelH = Math.min(600, Math.max(MIN_HEIGHT, height - 40));
        int panelX = (width - panelW) / 2;
        int panelY = (height - panelH) / 2;

        // Check if we have room for three-column layout
        showInspector = panelW >= (NAV_WIDTH + 300 + INSPECTOR_WIDTH + 40);

        contentX = panelX;
        contentY = panelY + HEADER_HEIGHT;
        contentW = panelW;
        contentH = panelH - HEADER_HEIGHT - FOOTER_HEIGHT;

        if (showInspector) {
            inspectorX = panelX + NAV_WIDTH + 300 + 20;
            inspectorW = INSPECTOR_WIDTH;
        } else {
            inspectorX = 0;
            inspectorW = 0;
        }
    }

    private void onNavSelect(PageId page) {
        if (page == activePage) return;

        // Remove old page widgets
        for (AbstractWidget widget : activePageInstance.getWidgets()) {
            this.removeWidget(widget);
        }

        activePage = page;
        activePageInstance = pages.get(page.ordinal());
        activePageInstance.init();

        // Add new page widgets
        for (AbstractWidget widget : activePageInstance.getWidgets()) {
            addRenderableWidget(widget);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g, mouseX, mouseY, partialTick);

        // Draw panel background
        LotmUiStyle.drawDossierPanel(g, contentX, contentY - HEADER_HEIGHT, contentW, contentH + HEADER_HEIGHT + FOOTER_HEIGHT);

        // Draw header
        drawHeader(g);

        // Draw footer (quick slot bar)
        drawFooter(g);

        // Draw navigation rail
        navigationRail.render(g, mouseX, mouseY, partialTick);

        // Draw active page
        if (activePageInstance != null) {
            activePageInstance.render(g, mouseX, mouseY, partialTick);
        }

        // Draw inspector panel
        if (showInspector) {
            drawInspector(g, mouseX, mouseY, partialTick);
        }

        // Draw tooltips
        super.render(g, mouseX, mouseY, partialTick);
    }

    private void drawHeader(GuiGraphics g) {
        int x = contentX;
        int y = contentY - HEADER_HEIGHT;
        int w = contentW;

        // Header background
        g.fill(x, y, x + w, y + HEADER_HEIGHT, LotmUiPalette.PANEL_HEADER);

        // Title with pathway
        var font = this.font;
        Minecraft mc = Minecraft.getInstance();
        String titleText = Component.translatable("screen.lotm.dossier.title").getString();

        if (mc.player != null) {
            PlayerState state = mc.player.getData(PlayerStateProvider.type());
            if (state.isBeyonder()) {
                titleText = Component.translatable("screen.lotm.dossier.title.beyonder",
                        state.pathway().getPath(), state.sequence()).getString();
            }
        }

        g.drawString(font, titleText, x + 16, y + 10, LotmUiPalette.GOLD, false);

        // Record number
        String recordNo = "RECORD NO. 0001";
        int recordW = font.width(recordNo);
        g.drawString(font, recordNo, x + w - recordW - 16, y + 10, LotmUiPalette.MUTED, false);

        // Close button hint
        String closeHint = Component.translatable("screen.lotm.dossier.close_hint").getString();
        g.drawString(font, closeHint, x + 16, y + HEADER_HEIGHT - 14, LotmUiPalette.MUTED, false);
    }

    private void drawFooter(GuiGraphics g) {
        int x = contentX;
        int y = contentY + contentH;
        int w = contentW;

        // Footer background
        g.fill(x, y, x + w, y + FOOTER_HEIGHT, LotmUiPalette.PANEL_INSET);

        // Quick slot indicators
        var font = this.font;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            dev.lucid.lotm.state.ProgressData progress = mc.player.getData(dev.lucid.lotm.state.PlayerStateProvider.progressType());
            var slots = progress.wheelSlots();

            int slotSize = 28;
            int gap = 6;
            int totalW = slots.size() * slotSize + (slots.size() - 1) * gap;
            int startX = x + (w - totalW) / 2;
            int slotY = y + (FOOTER_HEIGHT - slotSize) / 2;

            for (int i = 0; i < slots.size(); i++) {
                int sx = startX + i * (slotSize + gap);
                int sy = slotY;

                // Slot background
                g.fill(sx, sy, sx + slotSize, sy + slotSize, LotmUiPalette.PANEL);
                g.fill(sx, sy, sx + slotSize, sy + 1, LotmUiPalette.BORDER);
                g.fill(sx, sy + slotSize - 1, sx + slotSize, sy + slotSize, LotmUiPalette.BORDER);
                g.fill(sx, sy, sx + 1, sy + slotSize, LotmUiPalette.BORDER);
                g.fill(sx + slotSize - 1, sy, sx + slotSize, sy + slotSize, LotmUiPalette.BORDER);

                // Slot number / key hint
                String keyHint = switch (i) {
                    case 0 -> "Z";
                    case 1 -> "X";
                    case 2 -> "C";
                    default -> "R";
                };
                g.drawString(font, keyHint, sx + 4, sy + 4, LotmUiPalette.MUTED, false);

                // Ability name if equipped
                if (!dev.lucid.lotm.state.ProgressData.NONE.equals(slots.get(i).id())) {
                    dev.lucid.lotm.ability.Ability ability = dev.lucid.lotm.core.LotmRegistries.ABILITY_REGISTRY != null
                            ? dev.lucid.lotm.core.LotmRegistries.ABILITY_REGISTRY.get(slots.get(i).id()) : null;
                    if (ability != null) {
                        String name = Component.translatable(ability.nameKey()).getString();
                        if (name.length() > 12) name = name.substring(0, 10) + "..";
                        g.drawString(font, name, sx + 4, sy + 14, LotmUiPalette.IVORY, false);
                    }
                }
            }
        }

        // Hold R hint
        String holdHint = Component.translatable("screen.lotm.dossier.hold_r").getString();
        int hintX = x + w - font.width(holdHint) - 16;
        g.drawString(font, holdHint, hintX, y + FOOTER_HEIGHT / 2 - 4, LotmUiPalette.GOLD, false);
    }

    private void drawInspector(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int x = inspectorX;
        int y = contentY;
        int w = inspectorW;
        int h = contentH;

        // Inspector background
        g.fill(x, y, x + w, y + h, LotmUiPalette.PANEL_RAISED);
        g.fill(x, y, x + w, y + 1, LotmUiPalette.BORDER);
        g.fill(x, y + h - 1, x + w, y + h, LotmUiPalette.BORDER);
        g.fill(x, y, x + 1, y + h, LotmUiPalette.BORDER);
        g.fill(x + w - 1, y, x + w, y + h, LotmUiPalette.BORDER);

        // Title
        var font = this.font;
        g.drawString(font, Component.translatable("screen.lotm.dossier.inspector.title").getString(), x + 10, y + 8, LotmUiPalette.GOLD, false);

        // Selected skill info (if any)
        if (activePageInstance instanceof SkillsPage skillsPage) {
            dev.lucid.lotm.ability.Ability selected = skillsPage.getSelectedAbility();
            if (selected != null) {
                drawSkillInspector(g, x + 10, y + 28, w - 20, selected);
            }
        }
    }

    private void drawSkillInspector(GuiGraphics g, int x, int y, int w, dev.lucid.lotm.ability.Ability ability) {
        var font = this.font;
        int lineH = 12;

        // Name
        g.drawString(font, Component.translatable(ability.nameKey()).getString(), x, y, LotmUiPalette.GOLD, false);
        y += lineH + 4;

        // Activation type
        String actType = Component.translatable("ability.lotm.activation." + ability.activation().name().toLowerCase()).getString();
        g.drawString(font, Component.translatable("screen.lotm.skills.activation", actType).getString(), x, y, LotmUiPalette.IVORY, false);
        y += lineH;

        // Cost
        g.drawString(font, Component.translatable("screen.lotm.skills.cost", (int) ability.spiritualityCost()).getString(), x, y, LotmUiPalette.SPIRIT, false);
        y += lineH;

        // Cooldown
        g.drawString(font, Component.translatable("screen.lotm.skills.cooldown", ability.cooldownTicks() / 20).getString(), x, y, LotmUiPalette.MUTED, false);
        y += lineH;

        // Windup/Recovery
        g.drawString(font, Component.translatable("screen.lotm.skills.windup_recovery", ability.windupTicks(), ability.recoveryTicks()).getString(), x, y, LotmUiPalette.MUTED, false);
        y += lineH + 6;

        // Mastery
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            dev.lucid.lotm.state.PlayerState state = mc.player.getData(dev.lucid.lotm.state.PlayerStateProvider.type());
            int masteryPoints = state.mastery().getOrDefault(ability.id(), 0);
            int masteryLevel = dev.lucid.lotm.state.PlayerState.masteryLevel(masteryPoints);
            g.drawString(font, Component.translatable("screen.lotm.skills.mastery", masteryLevel, masteryPoints).getString(), x, y, LotmUiPalette.GOLD, false);
            y += lineH + 6;
        }

        // Description
        String descKey = ability.nameKey() + ".desc";
        String desc = Component.translatable(descKey).getString();
        if (!desc.equals(descKey)) {
            // Wrap description
            int maxW = w - 4;
            List<String> wrapped = wrapText(font, desc, maxW);
            for (String line : wrapped) {
                g.drawString(font, line, x, y, LotmUiPalette.IVORY, false);
                y += lineH;
            }
        }
    }

    private List<String> wrapText(net.minecraft.client.gui.Font font, String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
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
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        super.onClose();
        // Clean up
        for (AbstractWidget widget : persistentWidgets) {
            this.removeWidget(widget);
        }
    }

    // Accessors for pages
    public int getContentX() { return contentX; }
    public int getContentY() { return contentY; }
    public int getContentW() { return contentW; }
    public int getContentH() { return contentH; }
    public int getNavWidth() { return NAV_WIDTH; }
    public boolean hasInspector() { return showInspector; }
    public int getInspectorX() { return inspectorX; }
    public int getInspectorW() { return inspectorW; }
    public Page getActivePage() { return activePageInstance; }
}