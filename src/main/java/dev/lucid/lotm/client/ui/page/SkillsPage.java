package dev.lucid.lotm.client.ui.page;

import dev.lucid.lotm.client.ui.CharacterDossierScreen;
import dev.lucid.lotm.client.ui.theme.LotmUiPalette;
import dev.lucid.lotm.client.ui.theme.LotmUiStyle;
import dev.lucid.lotm.core.LotmRegistries;
import dev.lucid.lotm.state.PlayerState;
import dev.lucid.lotm.state.PlayerStateProvider;
import dev.lucid.lotm.state.ProgressData;
import dev.lucid.lotm.ability.Ability;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Skills page — searchable catalogue, detail inspector, loadout editor.
 */
public class SkillsPage implements Page {
    private final CharacterDossierScreen screen;
    private final List<AbstractWidget> widgets = new ArrayList<>();

    private EditBox searchBox;
    private List<Ability> allAbilities = Collections.emptyList();
    private List<Ability> filteredAbilities = Collections.emptyList();
    private Ability selectedAbility = null;
    private int scrollOffset = 0;
    private static final int ENTRY_HEIGHT = 28;
    private static final int LIST_X_OFFSET = 16;
    private static final int LIST_WIDTH = 280;
    private static final int MAX_VISIBLE = 10;

    public SkillsPage(CharacterDossierScreen screen) {
        this.screen = screen;
    }

    @Override
    public void init() {
        widgets.clear();

        if (Minecraft.getInstance().player == null) return;
        refreshAbilityList();

        int x = screen.getContentX() + screen.getNavWidth() + 16;
        int y = screen.getContentY() + 12;
        int w = screen.getContentW() - screen.getNavWidth() - 32;

        // Search box
        searchBox = new EditBox(Minecraft.getInstance().font, x, y, LIST_WIDTH, 20, Component.translatable("screen.lotm.skills.search"));
        searchBox.setMaxLength(50);
        searchBox.setValue("");
        searchBox.setResponder(this::onSearchChanged);
        widgets.add(searchBox);
        y += 28;

        // Category filter tabs (placeholder for now)
        String[] categories = {"All", "Active", "Passive", "Toggle", "Channelled", "Ritual"};
        int tabX = x;
        for (String cat : categories) {
            // Simple text tabs for now
            tabX += fontWidth(cat) + 12;
        }
        y += 8;
    }

    private void refreshAbilityList() {
        if (LotmRegistries.ABILITY_REGISTRY == null) {
            allAbilities = Collections.emptyList();
            return;
        }
        allAbilities = new ArrayList<>();
        for (Ability ability : LotmRegistries.ABILITY_REGISTRY) {
            allAbilities.add(ability);
        }
        onSearchChanged(searchBox != null ? searchBox.getValue() : "");
    }

    private void onSearchChanged(String query) {
        String lower = query.toLowerCase();
        filteredAbilities = allAbilities.stream()
                .filter(a -> query.isEmpty() ||
                        Component.translatable(a.nameKey()).getString().toLowerCase().contains(lower) ||
                        a.id().getPath().toLowerCase().contains(lower))
                .collect(Collectors.toList());
        scrollOffset = 0;
        if (selectedAbility != null && !filteredAbilities.contains(selectedAbility)) {
            selectedAbility = filteredAbilities.isEmpty() ? null : filteredAbilities.get(0);
        }
    }

    private int fontWidth(String text) {
        return Minecraft.getInstance().font.width(text);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (Minecraft.getInstance().player == null) return;

        int x = screen.getContentX() + screen.getNavWidth() + 16;
        int y = screen.getContentY() + 12 + 50; // below search
        int w = screen.getContentW() - screen.getNavWidth() - 32;
        var font = Minecraft.getInstance().font;

        // Skill list panel
        int listX = x;
        int listY = y;
        int listW = LIST_WIDTH;
        int listH = MAX_VISIBLE * ENTRY_HEIGHT + 4;

        LotmUiStyle.drawCard(g, listX - 2, listY - 2, listW + 4, listH + 4);

        // Header
        g.drawString(font, Component.translatable("screen.lotm.skills.library", filteredAbilities.size()).getString(),
                listX + 8, listY + 4, LotmUiPalette.GOLD, false);

        // Entries
        int entryY = listY + 20;
        int end = Math.min(scrollOffset + MAX_VISIBLE, filteredAbilities.size());

        for (int i = scrollOffset; i < end; i++) {
            Ability ability = filteredAbilities.get(i);
            int entryX = listX + 4;
            boolean isSelected = ability == selectedAbility;

            // Entry background
            int bgColor = isSelected ? LotmUiPalette.BUTTON_SELECTED : LotmUiPalette.PANEL_INSET;
            g.fill(entryX, entryY, entryX + listW - 8, entryY + ENTRY_HEIGHT, bgColor);
            if (isSelected) {
                g.fill(entryX, entryY, entryX + 3, entryY + ENTRY_HEIGHT, LotmUiPalette.GOLD);
            }

            // State indicator
            int stateColor = getAbilityStateColor(ability);
            g.fill(entryX + 2, entryY + 4, entryX + 10, entryY + ENTRY_HEIGHT - 4, stateColor);

            // Name
            String name = Component.translatable(ability.nameKey()).getString();
            g.drawString(font, name, entryX + 16, entryY + 6, isSelected ? LotmUiPalette.GOLD : LotmUiPalette.IVORY, false);

            // Category/activation
            String cat = Component.translatable("ability.lotm.activation." + ability.activation().name().toLowerCase()).getString();
            g.drawString(font, cat, entryX + 16, entryY + 16, LotmUiPalette.MUTED, false);

            entryY += ENTRY_HEIGHT;
        }

        // Empty state
        if (filteredAbilities.isEmpty()) {
            String empty = allAbilities.isEmpty()
                    ? Component.translatable("screen.lotm.skills.empty.no_skills").getString()
                    : Component.translatable("screen.lotm.skills.empty.no_match").getString();
            g.drawString(font, empty, listX + 8, listY + 20, LotmUiPalette.MUTED, false);
        }

        // Loadout editor (bottom)
        drawLoadoutEditor(g, x, y + listH + 16, w);
    }

    private int getAbilityStateColor(Ability ability) {
        if (Minecraft.getInstance().player == null) return LotmUiPalette.MUTED;

        ProgressData progress = Minecraft.getInstance().player.getData(dev.lucid.lotm.state.PlayerStateProvider.progressType());
        boolean equipped = false;
        for (ProgressData.Slot slot : progress.wheelSlots()) {
            if (slot.id().equals(ability.id())) {
                equipped = true;
                break;
            }
        }

        if (!equipped) return LotmUiPalette.MUTED;

        // Check cooldown
        int cooldown = progress.cooldowns().getOrDefault(ability.id(), 0);
        if (cooldown > 0) return LotmUiPalette.WARNING;

        // Check spirituality
        PlayerState state = Minecraft.getInstance().player.getData(dev.lucid.lotm.state.PlayerStateProvider.type());
        if (state.spirituality() < ability.spiritualityCost()) return LotmUiPalette.CRIMSON;

        return LotmUiPalette.HEALTHY;
    }

    private void drawLoadoutEditor(GuiGraphics g, int x, int y, int w) {
        var font = Minecraft.getInstance().font;

        LotmUiStyle.drawCard(g, x, y, w, 80);

        int textX = x + 12;
        int textY = y + 8;

        g.drawString(font, Component.translatable("screen.lotm.skills.loadout").getString(), textX, textY, LotmUiPalette.GOLD, false);
        textY += 18;

        if (Minecraft.getInstance().player == null) return;
        ProgressData progress = Minecraft.getInstance().player.getData(dev.lucid.lotm.state.PlayerStateProvider.progressType());
        var slots = progress.wheelSlots();

        int slotSize = 40;
        int gap = 8;
        int totalW = slots.size() * slotSize + (slots.size() - 1) * gap;
        int startX = x + (w - totalW) / 2;

        for (int i = 0; i < slots.size(); i++) {
            int sx = startX + i * (slotSize + gap);
            int sy = textY;

            // Slot background
            g.fill(sx, sy, sx + slotSize, sy + slotSize, LotmUiPalette.PANEL_INSET);
            g.fill(sx, sy, sx + slotSize, sy + 1, LotmUiPalette.BORDER);
            g.fill(sx, sy + slotSize - 1, sx + slotSize, sy + slotSize, LotmUiPalette.BORDER);
            g.fill(sx, sy, sx + 1, sy + slotSize, LotmUiPalette.BORDER);
            g.fill(sx + slotSize - 1, sy, sx + slotSize, sy + slotSize, LotmUiPalette.BORDER);

            // Key hint
            String keyHint = switch (i) {
                case 0 -> "Z";
                case 1 -> "X";
                case 2 -> "C";
                default -> "R";
            };
            g.drawString(font, keyHint, sx + 4, sy + 2, LotmUiPalette.MUTED, false);

            // Slot number
            String slotNum = String.valueOf(i + 1);
            g.drawString(font, slotNum, sx + slotSize - 4 - font.width(slotNum), sy + 2, LotmUiPalette.MUTED, false);

            // Ability name
            if (!ProgressData.NONE.equals(slots.get(i).id())) {
                dev.lucid.lotm.ability.Ability ability = dev.lucid.lotm.core.LotmRegistries.ABILITY_REGISTRY != null
                        ? dev.lucid.lotm.core.LotmRegistries.ABILITY_REGISTRY.get(slots.get(i).id()) : null;
                if (ability != null) {
                    String name = Component.translatable(ability.nameKey()).getString();
                    if (name.length() > 14) name = name.substring(0, 12) + "..";
                    g.drawString(font, name, sx + (slotSize - font.width(name)) / 2, sy + 18, LotmUiPalette.IVORY, false);
                }
            } else {
                g.drawString(font, Component.translatable("screen.lotm.skills.empty_slot").getString(),
                        sx + (slotSize - font.width(Component.translatable("screen.lotm.skills.empty_slot").getString())) / 2,
                        sy + 18, LotmUiPalette.DIM, false);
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

    public Ability getSelectedAbility() {
        return selectedAbility;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return false;

        int x = screen.getContentX() + screen.getNavWidth() + 16;
        int y = screen.getContentY() + 12 + 50;
        int listX = x + 4;
        int listY = y + 20;

        if (mouseX >= listX && mouseX <= listX + LIST_WIDTH - 8 &&
                mouseY >= listY && mouseY <= listY + MAX_VISIBLE * ENTRY_HEIGHT) {
            int relativeY = (int) (mouseY - listY);
            int index = scrollOffset + relativeY / ENTRY_HEIGHT;
            if (index >= 0 && index < filteredAbilities.size()) {
                selectedAbility = filteredAbilities.get(index);
                return true;
            }
        }

        // Check loadout slot clicks for equip
        if (Minecraft.getInstance().player != null) {
            ProgressData progress = Minecraft.getInstance().player.getData(dev.lucid.lotm.state.PlayerStateProvider.progressType());
            int slotSize = 40;
            int gap = 8;
            var slots = progress.wheelSlots();
            int totalW = slots.size() * slotSize + (slots.size() - 1) * gap;
            int loadoutX = x + (screen.getContentW() - screen.getNavWidth() - 32 - totalW) / 2;
            int loadoutY = y + 300 + 16 + 80; // approximate

            for (int i = 0; i < slots.size(); i++) {
                int sx = loadoutX + i * (slotSize + gap);
                int sy = loadoutY;
                if (mouseX >= sx && mouseX <= sx + slotSize &&
                        mouseY >= sy && mouseY <= sy + slotSize) {
                    if (selectedAbility != null) {
                        dev.lucid.lotm.network.EquipAbilityPacket.send(i, selectedAbility.id());
                        return true;
                    }
                }
            }
        }

        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (filteredAbilities.size() > MAX_VISIBLE) {
            scrollOffset = Math.max(0, Math.min(filteredAbilities.size() - MAX_VISIBLE, scrollOffset - (int) delta));
            return true;
        }
        return false;
    }
}