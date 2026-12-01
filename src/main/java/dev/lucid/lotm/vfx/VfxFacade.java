package dev.lucid.lotm.vfx;

import net.minecraft.world.phys.Vec3;

/**
 * Abstraction over particle/post-processing libraries. The universal backend is a no-op
 * (gameplay never depends on VFX). Optional adapters (Veil/Lodestone) are isolated in compat.
 */
public interface VfxFacade {
    void play(String effectId, Vec3 origin, Vec3 direction, int seed, float intensity);

    static VfxFacade get() {
        return Holder.INSTANCE;
    }

    final class Holder {
        private static final VfxFacade INSTANCE = new UniversalVfx();
        private Holder() {}
    }
}