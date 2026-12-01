package dev.lucid.lotm.audio;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Universal backend: plays a vanilla sound event resolved by id (falls back silently). */
public final class UniversalAudio implements AudioFacade {
    @Override
    public void play(Level level, Vec3 origin, String soundId) {
        SoundEvent sound = BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.tryParse(soundId));
        if (sound == null) return;
        level.playSound(null, origin.x, origin.y, origin.z, sound, SoundSource.PLAYERS, 1.0F, 1.0F);
    }
}