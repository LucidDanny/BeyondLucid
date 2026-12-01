package dev.lucid.lotm.ability;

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

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Server-authoritative ability execution: cost, cooldown, windup, resolve, recovery, interruption. */
public final class AbilityEngine {
    private static final Map<UUID, Cast> CASTS = new HashMap<>();

    private record Cast(Ability ability, int tick, boolean resolved) {}

    private AbilityEngine() {}

    public static Ability get(ResourceLocation id) {
        return LotmRegistries.ABILITY_REGISTRY == null ? null : LotmRegistries.ABILITY_REGISTRY.get(id);
    }

    public static void tryActivate(ServerPlayer player, int slot) {
        ProgressData progress = player.getData(PlayerStateProvider.progressType());
        if (slot < 0 || slot >= progress.equippedSlots().size()) return;
        ResourceLocation id = progress.equippedSlots().get(slot);
        Ability ability = get(id);
        if (ability == null) return;
        if (CASTS.containsKey(player.getUUID())) return;

        int cooldown = progress.cooldowns().getOrDefault(id, 0);
        if (cooldown > 0) {
            player.displayClientMessage(Component.translatable("ability.lotm.cooldown", cooldown / 20), true);
            return;
        }

        PlayerState state = player.getData(PlayerStateProvider.type());
        if (state.spirituality() < ability.spiritualityCost()) {
            player.displayClientMessage(Component.translatable("ability.lotm.no_spirituality"), true);
            return;
        }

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
                continue;
            }

            int tick = cast.tick() + 1;
            if (!cast.resolved() && tick >= cast.ability().windupTicks()) {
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
