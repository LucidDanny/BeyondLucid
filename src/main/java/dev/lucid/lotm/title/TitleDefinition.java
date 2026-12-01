package dev.lucid.lotm.title;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

/**
 * Data-driven "Title" (ORV/manhwa-inspired, original): earned from deeds, grants a small
 * passive bonus (e.g., max Spirituality). Purely additive; never replaces canon.
 */
public record TitleDefinition(
        ResourceLocation id,
        String nameKey,
        String descKey,
        float maxSpiritualityBonus
) {
    public static final Codec<TitleDefinition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("id").forGetter(TitleDefinition::id),
            Codec.STRING.fieldOf("name").forGetter(TitleDefinition::nameKey),
            Codec.STRING.fieldOf("description").forGetter(TitleDefinition::descKey),
            Codec.FLOAT.optionalFieldOf("maxSpiritualityBonus", 0.0F).forGetter(TitleDefinition::maxSpiritualityBonus)
    ).apply(instance, TitleDefinition::new));
}