package dev.lucid.lotm.client;

import dev.lucid.lotm.LotmMod;
import dev.lucid.lotm.client.ui.AbilityWheelScreen;
import dev.lucid.lotm.client.ui.CharacterDossierScreen;
import dev.lucid.lotm.client.ui.theme.LotmUiPalette;
import dev.lucid.lotm.client.ui.theme.LotmUiStyle;
import dev.lucid.lotm.state.PlayerState;
import dev.lucid.lotm.state.PlayerStateProvider;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

public final class LotmModClient {
    private LotmModClient() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(RegisterKeyMappingsEvent.class, LotmKeybinds::register);
        modBus.addListener(RegisterGuiLayersEvent.class, LotmModClient::onRegisterLayers);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(LotmModClient::onClientTick);
    }

    private static void onRegisterLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(LotmMod.MOD_ID, "hud"), HudLayer.INSTANCE);
    }

    private static void onClientTick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;
        while (LotmKeybinds.OPEN_MENU.consumeClick()) {
            mc.setScreen(new CharacterDossierScreen());
        }
        while (LotmKeybinds.OPEN_STATUS.consumeClick()) {
            mc.setScreen(new CharacterDossierScreen());
        }
        while (LotmKeybinds.OPEN_CODEX.consumeClick()) {
            mc.setScreen(new CharacterDossierScreen());
        }
        // Open wheel on initial press of R (hold to expand, release to cast)
        while (LotmKeybinds.WHEEL.consumeClick()) {
            mc.setScreen(new AbilityWheelScreen());
        }
        while (LotmKeybinds.SLOT_1.consumeClick()) {
            dev.lucid.lotm.network.UseAbilityPacket.send(0);
        }
        while (LotmKeybinds.SLOT_2.consumeClick()) {
            dev.lucid.lotm.network.UseAbilityPacket.send(1);
        }
        while (LotmKeybinds.SLOT_3.consumeClick()) {
            dev.lucid.lotm.network.UseAbilityPacket.send(2);
        }
    }

    public static final class HudLayer implements LayeredDraw.Layer {
        public static final HudLayer INSTANCE = new HudLayer();

        @Override
        public void render(GuiGraphics g, DeltaTracker deltaTracker) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui) return;

            PlayerState state = mc.player.getData(PlayerStateProvider.type());
            int x = 8;
            int y = 8;
            int barW = 140;
            int barH = 10;

            // Spirituality bar
            LotmUiStyle.drawProgressBar(g, x, y, barW, barH,
                    state.maxSpirituality() > 0 ? state.spirituality() / state.maxSpirituality() : 0,
                    LotmUiPalette.SPIRIT, LotmUiPalette.PANEL_INSET);
            String spText = "SP " + (int) state.spirituality() + " / " + (int) state.maxSpirituality();
            g.drawString(mc.font, spText, x + (barW - mc.font.width(spText)) / 2, y + (barH - 9) / 2, LotmUiPalette.IVORY, true);

            y += barH + 6;

            // Madness bar
            int madColor = state.madness() >= 80 ? LotmUiPalette.CRIMSON
                    : state.madness() >= 50 ? LotmUiPalette.WARNING : LotmUiPalette.HEALTHY;
            LotmUiStyle.drawProgressBar(g, x, y, barW, barH,
                    state.madness() / 100f, madColor, LotmUiPalette.PANEL_INSET);
            String madText = "MAD " + (int) state.madness() + " / 100";
            g.drawString(mc.font, madText, x + (barW - mc.font.width(madText)) / 2, y + (barH - 9) / 2, LotmUiPalette.IVORY, true);

            dev.lucid.lotm.state.ProgressData progress = mc.player.getData(dev.lucid.lotm.state.PlayerStateProvider.progressType());
            if (progress.hasScenario()) {
                y += barH + 6;
                int sec = progress.scenarioTicksLeft() / 20;
                String scenarioText = progress.scenarioCompleted() ? "Scenario: Complete" : "Scenario: " + sec + "s";
                LotmUiStyle.drawProgressBar(g, x, y, barW, 8,
                        progress.scenarioCompleted() ? 1.0f : 1.0f - (float) progress.scenarioTicksLeft() / 600f,
                        progress.scenarioCompleted() ? LotmUiPalette.HEALTHY : LotmUiPalette.GOLD,
                        LotmUiPalette.PANEL_INSET);
                g.drawString(mc.font, scenarioText, x + (barW - mc.font.width(scenarioText)) / 2, y + (8 - 9) / 2, LotmUiPalette.IVORY, true);
            }
        }
    }
}