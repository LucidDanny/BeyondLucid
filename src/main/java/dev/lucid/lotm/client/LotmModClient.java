package dev.lucid.lotm.client;

import dev.lucid.lotm.LotmMod;
import dev.lucid.lotm.client.ui.StatusScreen;
import dev.lucid.lotm.state.PlayerState;
import dev.lucid.lotm.state.PlayerStateProvider;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.DistExecutor;
import net.neoforged.neoforge.client.event.RegisterGuiOverlaysEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.overlay.IGuiOverlay;

public final class LotmModClient {
    private LotmModClient() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(RegisterKeyMappingsEvent.class, LotmKeybinds::register);
        modBus.addListener(RegisterGuiOverlaysEvent.class, LotmModClient::onRegisterOverlays);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(LotmModClient::onClientTick);
    }

    private static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll(LotmMod.MOD_ID + ":hud", HudOverlay.INSTANCE);
    }

    private static void onClientTick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;
        while (LotmKeybinds.OPEN_STATUS.consumeClick()) {
            mc.setScreen(new StatusScreen());
        }
        while (LotmKeybinds.ABILITY_WHEEL.consumeClick()) {
            // P0: ability wheel stub — no screen yet.
        }
    }

    public static final class HudOverlay implements IGuiOverlay {
        public static final HudOverlay INSTANCE = new HudOverlay();

        @Override
        public void render(GuiGraphics g, DeltaTracker deltaTracker) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui) return;
            PlayerState state = mc.player.getData(PlayerStateProvider.PLAYER_STATE);
            int x = 6;
            int y = 6;
            g.fill(x, y, x + 120, y + 2, 0xFF3FC8FF);
            g.drawString(mc.font, "SP " + (int) state.spirituality() + "/" + (int) state.maxSpirituality(), x, y + 4, 0xFFD8F4FF, true);
            g.fill(x, y + 16, x + 120, y + 18, 0xFFFF4040);
            g.drawString(mc.font, "MAD " + (int) state.madness(), x, y + 20, 0xFFD8F4FF, true);
        }
    }
}