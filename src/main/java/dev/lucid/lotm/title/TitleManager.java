package dev.lucid.lotm.title;

import dev.lucid.lotm.core.LotmRegistries;
import dev.lucid.lotm.network.SyncPlayerStatePacket;
import dev.lucid.lotm.network.SyncProgressPacket;
import dev.lucid.lotm.state.PlayerState;
import dev.lucid.lotm.state.PlayerStateProvider;
import dev.lucid.lotm.state.ProgressData;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class TitleManager {
    private TitleManager() {}

    public static TitleDefinition get(ResourceLocation id) {
        return LotmRegistries.TITLE_REGISTRY == null ? null : LotmRegistries.TITLE_REGISTRY.get(id);
    }

    public static void grant(ServerPlayer player, ResourceLocation id) {
        TitleDefinition def = get(id);
        if (def == null) return;
        ProgressData progress = player.getData(PlayerStateProvider.progressType());
        if (progress.titles().contains(id)) return;

        player.setData(PlayerStateProvider.progressType(), progress.addTitle(id));

        PlayerState state = player.getData(PlayerStateProvider.type());
        float newMax = state.maxSpirituality() + def.maxSpiritualityBonus();
        float newCurrent = state.spirituality() + def.maxSpiritualityBonus();
        player.setData(PlayerStateProvider.type(), new PlayerState(
                state.pathway(), state.sequence(), newCurrent, newMax,
                state.digestion(), state.madness(), state.mastery()));

        player.displayClientMessage(Component.translatable("title.lotm.granted", Component.translatable(def.nameKey())), false);
        SyncPlayerStatePacket.send(player);
        SyncProgressPacket.send(player);
    }

    public static float totalBonus(ProgressData progress) {
        float total = 0.0F;
        if (LotmRegistries.TITLE_REGISTRY == null) return total;
        for (ResourceLocation id : progress.titles()) {
            TitleDefinition def = LotmRegistries.TITLE_REGISTRY.get(id);
            if (def != null) total += def.maxSpiritualityBonus();
        }
        return total;
    }
}