package dev.lucid.lotm.audio;

import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public interface AudioFacade {
    void play(Level level, Vec3 origin, String soundId);

    static AudioFacade get() {
        return Holder.INSTANCE;
    }

    final class Holder {
        private static final AudioFacade INSTANCE = new UniversalAudio();
        private Holder() {}
    }
}