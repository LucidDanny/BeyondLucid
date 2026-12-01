package dev.lucid.lotm.pathway;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

public record SequenceDefinition(ResourceLocation id, int sequence, String role) {
    public static final Codec<SequenceDefinition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("id").forGetter(SequenceDefinition::id),
            Codec.INT.fieldOf("sequence").forGetter(SequenceDefinition::sequence),
            Codec.STRING.fieldOf("role").forGetter(SequenceDefinition::role)
    ).apply(instance, SequenceDefinition::new));
}