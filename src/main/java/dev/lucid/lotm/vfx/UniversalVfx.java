package dev.lucid.lotm.vfx;

import dev.lucid.lotm.LotmMod;
import net.minecraft.world.phys.Vec3;

/** Universal (no-shader) backend: logs and does nothing else. Gameplay is unaffected. */
public final class UniversalVfx implements VfxFacade {
    @Override
    public void play(String effectId, Vec3 origin, Vec3 direction, int seed, float intensity) {
        LotmMod.LOGGER.debug("VFX {} at {} dir {} intensity {}", effectId, origin, direction, intensity);
    }
}