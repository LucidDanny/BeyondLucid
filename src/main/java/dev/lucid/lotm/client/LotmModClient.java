package dev.lucid.lotm.client;

import dev.lucid.lotm.LotmMod;
import dev.lucid.lotm.client.ui.AbilityWheelScreen;
import dev.lucid.lotm.client.ui.LotmMenuScreen;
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
            mc.setScreen(new LotmMenuScreen(LotmMenuScreen.Tab.STATUS));
        }
        while (LotmKeybinds.OPEN_STATUS.consumeClick()) {
            mc.setScreen(new LotmMenuScreen(LotmMenuScreen.Tab.STATUS));
        }
        while (LotmKeybinds.OPEN_CODEX.consumeClick()) {
            mc.setScreen(new LotmMenuScreen(LotmMenuScreen.Tab.CODEX));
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
            int x = 6;
            int y = 6;
            g.fill(x, y, x + 120, y + 2, 0xFF3FC8FF);
            g.drawString(mc.font, "SP " + (int) state.spirituality() + "/" + (int) state.maxSpirituality(), x, y + 4, 0xFFD8F4FF, true);
            g.fill(x, y + 16, x + 120, y + 18, 0xFFFF4040);
            g.drawString(mc.font, "MAD " + (int) state.madness(), x, y + 20, 0xFFD8F4FF, true);

            dev.lucid.lotm.state.ProgressData progress = mc.player.getData(dev.lucid.lotm.state.PlayerStateProvider.progressType());
            g.drawString(mc.font, "Insight " + progress.insight(), x, y + 34, 0xFFC8A0FF, true);
            if (progress.hasScenario()) {
                int sec = progress.scenarioTicksLeft() / 20;
                g.drawString(mc.font, progress.scenarioCompleted() ? "Scenario: objective done" : "Scenario: " + sec + "s", x, y + 46, 0xFFFFD070, true);
            }
        }
    }
}