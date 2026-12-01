package dev.lucid.lotm.ability;

import com.mojang.logging.LogUtils;
import dev.lucid.lotm.core.LotmRegistries;
import dev.lucid.lotm.network.SyncPlayerStatePacket;
import dev.lucid.lotm.network.SyncProgressPacket;
import dev.lucid.lotm.state.PlayerState;
import dev.lucid.lotm.state.PlayerStateProvider;
import dev.lucid.lotm.state.ProgressData;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Server-authoritative ability execution: cost, cooldown, windup, resolve, recovery, interruption. */
public final class AbilityEngine {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<UUID, Cast> CASTS = new HashMap<>();

    private record Cast(Ability ability, int tick, boolean resolved) {}

    private AbilityEngine() {}

    public static Ability get(ResourceLocation id) {
        if (LotmRegistries.ABILITY_REGISTRY == null) {
            LOGGER.warn("Ability registry is null when looking up {}", id);
            return null;
        }
        Ability ability = LotmRegistries.ABILITY_REGISTRY.get(id);
        if (ability == null) {
            LOGGER.debug("Ability not found in registry: {}", id);
        }
        return ability;
    }

    /** Equipped ability ids for a player (slot order, NONE entries included). */
    public static List<ResourceLocation> equipped(ServerPlayer player) {
        return new ArrayList<>(player.getData(PlayerStateProvider.progressType()).equippedSlots());
    }

    public static void tryActivate(ServerPlayer player, int slot) {
        ProgressData progress = player.getData(PlayerStateProvider.progressType());
        if (slot < 0 || slot >= progress.equippedSlots().size()) {
            LOGGER.debug("tryActivate: invalid slot {} (size {})", slot, progress.equippedSlots().size());
            return;
        }
        ResourceLocation id = progress.equippedSlots().get(slot);
        Ability ability = get(id);
        if (ability == null) {
            LOGGER.warn("tryActivate: ability not found for id {} in slot {}", id, slot);
            return;
        }
        if (CASTS.containsKey(player.getUUID())) {
            LOGGER.debug("tryActivate: player {} already casting", player.getUUID());
            return;
        }

        int cooldown = progress.cooldowns().getOrDefault(id, 0);
        if (cooldown > 0) {
            player.displayClientMessage(Component.translatable("ability.lotm.cooldown", cooldown / 20), true);
            LOGGER.debug("tryActivate: ability {} on cooldown {}s", id, cooldown / 20);
            return;
        }

        PlayerState state = player.getData(PlayerStateProvider.type());
        if (state.spirituality() < ability.spiritualityCost()) {
            player.displayClientMessage(Component.translatable("ability.lotm.no_spirituality"), true);
            LOGGER.debug("tryActivate: not enough spirituality ({} < {})", state.spirituality(), ability.spiritualityCost());
            return;
        }

        LOGGER.info("Activating ability {} (slot {}) for player {}: SP={}, cooldown={}, windup={}, recovery={}",
                id, slot, player.getUUID(), state.spirituality(), ability.cooldownTicks(), ability.windupTicks(), ability.recoveryTicks());

        player.setData(PlayerStateProvider.type(), state.withSpirituality(state.spirituality() - ability.spiritualityCost()));
        player.setData(PlayerStateProvider.progressType(), progress.withCooldown(id, ability.cooldownTicks()));
        CASTS.put(player.getUUID(), new Cast(ability, 0, false));
        SyncPlayerStatePacket.send(player);
        SyncProgressPacket.send(player);
    }

    public static void tickServer(ServerTickEvent.Post event) {
        tick();
    }

    public static void tick() {
        if (CASTS.isEmpty()) return;
        var server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            Cast cast = CASTS.get(player.getUUID());
            if (cast == null) continue;

            if (!cast.resolved() && player.hurtTime > 0) {
                CASTS.remove(player.getUUID());
                player.displayClientMessage(Component.translatable("ability.lotm.interrupted"), true);
                LOGGER.info("Ability interrupted for player {} (took damage)", player.getUUID());
                continue;
            }

            int tick = cast.tick() + 1;
            if (!cast.resolved() && tick >= cast.ability().windupTicks()) {
                LOGGER.info("Resolving ability {} for player {}", cast.ability().id(), player.getUUID());
                AbilityContext ctx = new AbilityContext(player, player.level(),
                        player.position(), player.getLookAngle(),
                        player.getData(PlayerStateProvider.type()),
                        player.getData(PlayerStateProvider.progressType()));
                cast.ability().resolve(ctx);
                cast = new Cast(cast.ability(), tick, true);
            }

            if (tick >= cast.ability().windupTicks() + cast.ability().recoveryTicks()) {
                CASTS.remove(player.getUUID());
            } else {
                CASTS.put(player.getUUID(), cast);
            }
        }
    }
}
