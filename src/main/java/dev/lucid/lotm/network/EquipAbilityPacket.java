package dev.lucid.lotm.network;

import dev.lucid.lotm.LotmMod;
import dev.lucid.lotm.ability.AbilityEngine;
import dev.lucid.lotm.state.PlayerStateProvider;
import dev.lucid.lotm.state.ProgressData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record EquipAbilityPacket(int slot, ResourceLocation abilityId) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<EquipAbilityPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(LotmMod.MOD_ID, "equip_ability"));

    public static final StreamCodec<RegistryFriendlyByteBuf, EquipAbilityPacket> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    EquipAbilityPacket::slot,
                    ResourceLocation.STREAM_CODEC,
                    EquipAbilityPacket::abilityId,
                    EquipAbilityPacket::new
            );

    public static void send(int slot, ResourceLocation abilityId) {
        PacketDistributor.sendToServer(new EquipAbilityPacket(slot, abilityId));
    }

    public static void handle(EquipAbilityPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                ProgressData progress = player.getData(PlayerStateProvider.progressType());
                if (packet.slot < 0 || packet.slot >= progress.equippedSlots().size()) return;
                ResourceLocation id = packet.abilityId;
                ResourceLocation NONE = ResourceLocation.fromNamespaceAndPath("lotm", "none");
                if (!NONE.equals(id) && AbilityEngine.get(id) == null) return;
                ProgressData updated = NONE.equals(id) ? progress.unequip(packet.slot) : progress.equip(packet.slot, id);
                player.setData(PlayerStateProvider.progressType(), updated);
                dev.lucid.lotm.network.SyncProgressPacket.send(player);
            }
        });
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}