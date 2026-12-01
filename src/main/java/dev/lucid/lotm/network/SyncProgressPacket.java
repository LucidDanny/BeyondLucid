package dev.lucid.lotm.network;

import dev.lucid.lotm.LotmMod;
import dev.lucid.lotm.state.PlayerStateProvider;
import dev.lucid.lotm.state.ProgressData;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncProgressPacket(ProgressData progress) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SyncProgressPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(LotmMod.MOD_ID, "sync_progress"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncProgressPacket> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.fromCodecWithRegistries(ProgressData.CODEC),
                    SyncProgressPacket::progress,
                    SyncProgressPacket::new
            );

    public static void send(ServerPlayer player) {
        ProgressData progress = player.getData(PlayerStateProvider.progressType());
        PacketDistributor.sendToPlayer(player, new SyncProgressPacket(progress));
    }

    public static void handle(SyncProgressPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            // Clientbound packet: update the local client player
            var mc = Minecraft.getInstance();
            if (mc.player != null) {
                mc.player.setData(PlayerStateProvider.progressType(), packet.progress);
            }
        });
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}