package dev.lucid.lotm.network;

import dev.lucid.lotm.LotmMod;
import dev.lucid.lotm.state.PlayerState;
import dev.lucid.lotm.state.PlayerStateProvider;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.RegisterPayloadHandlersEvent;

public record SyncPlayerStatePacket(PlayerState state) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SyncPlayerStatePacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(LotmMod.MOD_ID, "sync_player_state"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncPlayerStatePacket> STREAM_CODEC =
            StreamCodec.composite(
                    PlayerState.CODEC.streamCodec(),
                    SyncPlayerStatePacket::state,
                    SyncPlayerStatePacket::new
            );

    public static void send(ServerPlayer player) {
        PlayerState state = player.getData(PlayerStateProvider.PLAYER_STATE);
        PacketDistributor.sendToPlayer(player, new SyncPlayerStatePacket(state));
    }

    public static void handle(SyncPlayerStatePacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                player.setData(PlayerStateProvider.PLAYER_STATE, packet.state);
            }
        });
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}