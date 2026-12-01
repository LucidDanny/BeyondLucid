package dev.lucid.lotm.client.ui.tabs;

import dev.lucid.lotm.client.ui.LotmMenuScreen;
import dev.lucid.lotm.client.ui.widgets.SystemButton;
import dev.lucid.lotm.core.LotmRegistries;
import dev.lucid.lotm.network.EquipAbilityPacket;
import dev.lucid.lotm.state.PlayerStateProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import dev.lucid.lotm.ability.Ability;
import dev.lucid.lotm.state.ProgressData;

import java.util.ArrayList;
import java.util.List;

public class AbilitiesTab implements MenuTab {
    private static final ResourceLocation NONE = ResourceLocation.fromNamespaceAndPath("lotm", "none");
    private List<SystemButton> equipButtons = new ArrayList<>();

    @Override
    public void init(LotmMenuScreen screen) {
        // Clear old buttons from screen
        for (SystemButton btn : equipButtons) {
            screen.children().remove(btn);
        }
        equipButtons.clear();

        if (Minecraft.getInstance().player == null) return;
        ProgressData progress = Minecraft.getInstance().player.getData(PlayerStateProvider.progressType());

        if (LotmRegistries.ABILITY_REGISTRY == null) return;

        int x = screen.panelX + 10;
        int y = screen.getContentStartY() + 4 + 30; // header + first ability start
        int btnW = 40;
        int btnH = 16;
        int gap = 4;

        for (Ability ability : LotmRegistries.ABILITY_REGISTRY) {
            if (ability == null) continue;
            ResourceLocation id = ability.id();

            // Check if already equipped and in which slot
            int equippedSlot = -1;
            for (int i = 0; i < progress.equippedSlots().size(); i++) {
                if (id.equals(progress.equippedSlots().get(i))) {
                    equippedSlot = i;
                    break;
                }
            }

            // Equip buttons for slots 1, 2, 3
            int btnX = x + 10;
            int btnY = y;

            for (int slot = 0; slot < 3; slot++) {
                if (slot < progress.equippedSlots().size()) {
                    final int s = slot;
                    final ResourceLocation abilityId = id;
                    SystemButton btn = new SystemButton(btnX, btnY, btnW, btnH,
                            Component.translatable("screen.lotm.abilities.slot", s + 1),
                            () -> EquipAbilityPacket.send(s, abilityId));
                    equipButtons.add(btn);
                    screen.addTabWidget(btn);
                    btnX += btnW + gap;
                }
            }

            // Wheel slot button (add to next available slot)
            {
                final ResourceLocation abilityId = id;
                SystemButton btn = new SystemButton(btnX, btnY, 50, btnH,
                        Component.translatable("screen.lotm.abilities.wheel"),
                        () -> {
                            int nextSlot = progress.equippedSlots().size();
                            EquipAbilityPacket.send(nextSlot, abilityId);
                        });
                equipButtons.add(btn);
                screen.addTabWidget(btn);
                btnX += 50 + gap;
            }

            // Unequip button (only if equipped)
            if (equippedSlot >= 0) {
                final int s = equippedSlot;
                SystemButton btn = new SystemButton(btnX, btnY, 48, btnH,
                        Component.translatable("screen.lotm.abilities.unequip"),
                        () -> EquipAbilityPacket.send(s, NONE));
                equipButtons.add(btn);
                screen.addTabWidget(btn);
            }

            y += 28; // Space for next ability
        }
    }

    @Override
    public void render(LotmMenuScreen screen, GuiGraphics g, int mouseX, int mouseY, int contentStartY, float partialTick) {
        if (Minecraft.getInstance().player == null) return;
        ProgressData progress = Minecraft.getInstance().player.getData(PlayerStateProvider.progressType());
        var font = Minecraft.getInstance().font;

        int x = screen.panelX + 10;
        int y = contentStartY + 4;

        g.drawString(font, Component.translatable("screen.lotm.abilities.header"), x, y, 0xFFD8F4FF, false);
        y += 18;

        if (LotmRegistries.ABILITY_REGISTRY == null) {
            g.drawString(font, Component.translatable("screen.lotm.abilities.no_registry"), x, y, 0xFFFF6060, false);
            return;
        }

        for (Ability ability : LotmRegistries.ABILITY_REGISTRY) {
            if (ability == null) continue;
            ResourceLocation id = ability.id();

            // Ability name
            g.drawString(font, Component.translatable(ability.nameKey()), x, y, 0xFFD8F4FF, false);
            y += 12;

            // Cost/Cooldown
            g.drawString(font, Component.translatable("screen.lotm.abilities.cost_cd",
                    (int) ability.spiritualityCost(), ability.cooldownTicks() / 20), x + 10, y, 0xFFA0E0FF, false);
            y += 12;

            // Check if already equipped and in which slot
            int equippedSlot = -1;
            for (int i = 0; i < progress.equippedSlots().size(); i++) {
                if (id.equals(progress.equippedSlots().get(i))) {
                    equippedSlot = i;
                    break;
                }
            }

            if (equippedSlot >= 0) {
                g.drawString(font, Component.translatable("screen.lotm.abilities.equipped_slot", equippedSlot + 1), x + 10, y, 0xFF6FD8FF, false);
                y += 12;
            }

            y += 4; // Gap before buttons (buttons rendered via widgets)
            y += 20; // Button height + gap
        }
    }
}