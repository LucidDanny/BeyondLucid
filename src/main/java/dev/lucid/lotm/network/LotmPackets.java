package dev.lucid.lotm.network;

import dev.lucid.lotm.LotmMod;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class LotmPackets {
    private LotmPackets() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(LotmPackets::onRegisterPayloads);
    }

    private static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar(LotmMod.MOD_ID);
        registrar.playToClient(
                SyncPlayerStatePacket.TYPE,
                SyncPlayerStatePacket.STREAM_CODEC,
                SyncPlayerStatePacket::handle
        );
        registrar.playToClient(
                SyncProgressPacket.TYPE,
                SyncProgressPacket.STREAM_CODEC,
                SyncProgressPacket::handle
        );
        registrar.playToServer(
                UseAbilityPacket.TYPE,
                UseAbilityPacket.STREAM_CODEC,
                UseAbilityPacket::handle
        );
        registrar.playToServer(
                EquipAbilityPacket.TYPE,
                EquipAbilityPacket.STREAM_CODEC,
                EquipAbilityPacket::handle
        );
    }
}