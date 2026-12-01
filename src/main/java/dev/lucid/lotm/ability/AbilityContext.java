package dev.lucid.lotm.ability;

import dev.lucid.lotm.state.PlayerState;
import dev.lucid.lotm.state.ProgressData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public record AbilityContext(
        ServerPlayer caster,
        Level level,
        Vec3 origin,
        Vec3 direction,
        PlayerState state,
        ProgressData progress
) {
}