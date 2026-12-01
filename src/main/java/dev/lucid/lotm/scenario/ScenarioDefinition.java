package dev.lucid.lotm.scenario;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

/**
 * Data-driven "Scenario" (ORV-inspired, original): an objective with a deadline, a reward,
 * and a Madness penalty on failure. Scenarios layer on top of the LOTM canon backbone.
 */
public record ScenarioDefinition(
        ResourceLocation id,
        String nameKey,
        String objectiveKey,
        int deadlineTicks,
        int rewardInsight,
        float failureMadness
) {
    public static final Codec<ScenarioDefinition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("id").forGetter(ScenarioDefinition::id),
            Codec.STRING.fieldOf("name").forGetter(ScenarioDefinition::nameKey),
            Codec.STRING.fieldOf("objective").forGetter(ScenarioDefinition::objectiveKey),
            Codec.INT.fieldOf("deadline").forGetter(ScenarioDefinition::deadlineTicks),
            Codec.INT.fieldOf("reward").forGetter(ScenarioDefinition::rewardInsight),
            Codec.FLOAT.fieldOf("failureMadness").forGetter(ScenarioDefinition::failureMadness)
    ).apply(instance, ScenarioDefinition::new));
}