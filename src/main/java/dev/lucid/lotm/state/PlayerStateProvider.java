package dev.lucid.lotm.state;

import dev.lucid.lotm.LotmMod;
import dev.lucid.lotm.network.SyncPlayerStatePacket;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class PlayerStateProvider {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, LotmMod.MOD_ID);

    public static final AttachmentType<PlayerState> PLAYER_STATE = ATTACHMENTS.register("player_state",
            () -> AttachmentType.builder(PlayerState::empty)
                    .serialize(PlayerState.CODEC)
                    .copyOnDeath()
                    .build());

    private PlayerStateProvider() {}

    public static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
        NeoForge.EVENT_BUS.addListener(PlayerStateProvider::onLogin);
        NeoForge.EVENT_BUS.addListener(PlayerStateProvider::onRespawn);
    }

    private static void onLogin(PlayerEvent.PlayerLoggedIn event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SyncPlayerStatePacket.send(player);
        }
    }

    private static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SyncPlayerStatePacket.send(player);
        }
    }
}