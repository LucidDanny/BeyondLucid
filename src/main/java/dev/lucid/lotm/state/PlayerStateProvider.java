package dev.lucid.lotm.state;

import dev.lucid.lotm.LotmMod;
import dev.lucid.lotm.network.SyncPlayerStatePacket;
import dev.lucid.lotm.network.SyncProgressPacket;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class PlayerStateProvider {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, LotmMod.MOD_ID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<PlayerState>> PLAYER_STATE =
            ATTACHMENTS.register("player_state",
                    () -> AttachmentType.builder(PlayerState::empty)
                            .serialize(PlayerState.CODEC)
                            .copyOnDeath()
                            .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ProgressData>> PROGRESS =
            ATTACHMENTS.register("progress",
                    () -> AttachmentType.builder(ProgressData::empty)
                            .serialize(ProgressData.CODEC)
                            .copyOnDeath()
                            .build());

    private PlayerStateProvider() {}

    public static AttachmentType<PlayerState> type() {
        return PLAYER_STATE.get();
    }

    public static AttachmentType<ProgressData> progressType() {
        return PROGRESS.get();
    }

    public static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
        NeoForge.EVENT_BUS.addListener(PlayerStateProvider::onLogin);
        NeoForge.EVENT_BUS.addListener(PlayerStateProvider::onRespawn);
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SyncPlayerStatePacket.send(player);
            SyncProgressPacket.send(player);
        }
    }

    private static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SyncPlayerStatePacket.send(player);
            SyncProgressPacket.send(player);
        }
    }
}