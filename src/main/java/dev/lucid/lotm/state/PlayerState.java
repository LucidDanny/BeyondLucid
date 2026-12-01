package dev.lucid.lotm.state;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

public record PlayerState(
        ResourceLocation pathway,
        int sequence,
        float spirituality,
        float maxSpirituality,
        float digestion,
        float madness,
        Map<ResourceLocation, Integer> mastery
) {
    private static final ResourceLocation NONE = ResourceLocation.fromNamespaceAndPath("lotm", "none");

    public static PlayerState empty() {
        return new PlayerState(NONE, 0, 100.0F, 100.0F, 0.0F, 0.0F, new HashMap<>());
    }

    public static final Codec<PlayerState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.optionalFieldOf("pathway", NONE).forGetter(PlayerState::pathway),
            Codec.INT.optionalFieldOf("sequence", 0).forGetter(PlayerState::sequence),
            Codec.FLOAT.optionalFieldOf("spirituality", 100.0F).forGetter(PlayerState::spirituality),
            Codec.FLOAT.optionalFieldOf("maxSpirituality", 100.0F).forGetter(PlayerState::maxSpirituality),
            Codec.FLOAT.optionalFieldOf("digestion", 0.0F).forGetter(PlayerState::digestion),
            Codec.FLOAT.optionalFieldOf("madness", 0.0F).forGetter(PlayerState::madness),
            Codec.unboundedMap(ResourceLocation.CODEC, Codec.INT).optionalFieldOf("mastery", new HashMap<>()).forGetter(PlayerState::mastery)
    ).apply(instance, PlayerState::new));

    public PlayerState withMastery(ResourceLocation ability, int level) {
        Map<ResourceLocation, Integer> updated = new HashMap<>(this.mastery);
        updated.put(ability, level);
        return new PlayerState(pathway, sequence, spirituality, maxSpirituality, digestion, madness, updated);
    }
}