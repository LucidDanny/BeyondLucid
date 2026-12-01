package dev.lucid.lotm.scenario;

import dev.lucid.lotm.core.LotmRegistries;
import dev.lucid.lotm.network.SyncPlayerStatePacket;
import dev.lucid.lotm.network.SyncProgressPacket;
import dev.lucid.lotm.state.PlayerState;
import dev.lucid.lotm.state.PlayerStateProvider;
import dev.lucid.lotm.state.ProgressData;
import dev.lucid.lotm.title.TitleManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class ScenarioManager {
    private ScenarioManager() {}

    public static ScenarioDefinition get(ResourceLocation id) {
        return LotmRegistries.SCENARIO_REGISTRY == null ? null : LotmRegistries.SCENARIO_REGISTRY.get(id);
    }

    public static void start(ServerPlayer player, ResourceLocation id) {
        ScenarioDefinition def = get(id);
        if (def == null) return;
        ProgressData progress = player.getData(PlayerStateProvider.progressType());
        if (progress.hasScenario()) return;
        player.setData(PlayerStateProvider.progressType(), progress.startScenario(id, def.deadlineTicks()));
        player.displayClientMessage(Component.translatable("scenario.lotm.started", Component.translatable(def.nameKey())), false);
        SyncProgressPacket.send(player);
    }

    /** Called when the player performs the scenario's objective (P2: Spirit Vision). */
    public static void onSpiritVision(ServerPlayer player) {
        ProgressData progress = player.getData(PlayerStateProvider.progressType());
        if (!progress.hasScenario() || progress.scenarioCompleted()) return;
        if (!ScenarioRegistry.FIRST_VISION.getId().equals(progress.activeScenario())) return;
        player.setData(PlayerStateProvider.progressType(), progress.completeScenario());
        SyncProgressPacket.send(player);
    }

    public static void tick(ServerPlayer player) {
        ProgressData progress = player.getData(PlayerStateProvider.progressType());
        if (!progress.hasScenario()) return;
        ScenarioDefinition def = get(progress.activeScenario());
        if (def == null) {
            player.setData(PlayerStateProvider.progressType(), progress.clearScenario());
            return;
        }
        if (progress.scenarioCompleted()) {
            player.setData(PlayerStateProvider.progressType(), progress.clearScenario().addInsight(def.rewardInsight()));
            player.displayClientMessage(Component.translatable("scenario.lotm.complete", def.rewardInsight()), false);
            TitleManager.grant(player, dev.lucid.lotm.title.TitleRegistry.ROLE_ACTOR.getId());
            SyncPlayerStatePacket.send(player);
            SyncProgressPacket.send(player);
            return;
        }
        int left = progress.scenarioTicksLeft() - 1;
        if (left <= 0) {
            PlayerState state = player.getData(PlayerStateProvider.type());
            player.setData(PlayerStateProvider.type(), state.withMadness(state.madness() + def.failureMadness()));
            player.setData(PlayerStateProvider.progressType(), progress.clearScenario());
            player.displayClientMessage(Component.translatable("scenario.lotm.failed"), false);
            SyncPlayerStatePacket.send(player);
            SyncProgressPacket.send(player);
            return;
        }
        player.setData(PlayerStateProvider.progressType(), new ProgressData(
                progress.cooldowns(), progress.titles(), progress.insight(), progress.equippedSlots(),
                progress.activeScenario(), left, false));
    }
}