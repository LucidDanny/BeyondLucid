package dev.lucid.lotm.state;

import dev.lucid.lotm.core.LotmConfig;
import dev.lucid.lotm.network.SyncPlayerStatePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class PlayerTickHandler {
    private PlayerTickHandler() {}

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) return;
        PlayerState state = player.getData(PlayerStateProvider.type());
        if (!state.isBeyonder()) return;

        float regen = (float) LotmConfig.SPIRITUALITY_REGEN.get().doubleValue() / 20.0F;
        float spirituality = Math.min(state.maxSpirituality(), state.spirituality() + regen);
        float madness = Math.max(0.0F, state.madness() - 0.01F);

        float digestion = state.digestion();
        int sequence = state.sequence();
        float maxSpirituality = state.maxSpirituality();
        if (digestion >= PlayerState.DIGESTION_LIMIT && sequence > 5) {
            PlayerState advanced = state.advanceSequence();
            sequence = advanced.sequence();
            digestion = advanced.digestion();
            maxSpirituality = advanced.maxSpirituality();
        }

        PlayerState next = new PlayerState(state.pathway(), sequence, spirituality, maxSpirituality, digestion, madness, state.mastery());
        if (next.equals(state)) return;

        player.setData(PlayerStateProvider.type(), next);
        if (player instanceof ServerPlayer serverPlayer && serverPlayer.tickCount % 20 == 0) {
            SyncPlayerStatePacket.send(serverPlayer);
        }
    }
}