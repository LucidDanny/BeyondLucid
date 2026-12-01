package dev.lucid.lotm.services;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Internal service interfaces. Abilities call these, never third-party classes directly.
 * P0: marker interfaces only; implementations land in later phases.
 */
public final class LotmServices {
    private LotmServices() {}

    @FunctionalInterface
    public interface TargetingService {
        Vec3 resolve(LivingEntity caster, Vec3 origin, Vec3 direction, float range);
    }

    public interface EntityPolicyService {
        String classify(LivingEntity entity);
    }

    public interface VfxFacade {
        void play(String effectId, Vec3 origin, Vec3 direction, int seed, float intensity);
    }
}