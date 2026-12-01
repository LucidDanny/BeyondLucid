package dev.lucid.lotm.core;

import dev.lucid.lotm.LotmMod;
import dev.lucid.lotm.ability.Ability;
import dev.lucid.lotm.pathway.AcademyAction;
import dev.lucid.lotm.pathway.Pathway;
import dev.lucid.lotm.pathway.SequenceDefinition;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Registry;
import net.neoforged.neoforge.registries.NewRegistryEvent;

public final class LotmRegistries {
    public static final ResourceKey<Registry<Ability>> ABILITY_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(LotmMod.MOD_ID, "ability"));
    public static final ResourceKey<Registry<Pathway>> PATHWAY_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(LotmMod.MOD_ID, "pathway"));
    public static final ResourceKey<Registry<SequenceDefinition>> SEQUENCE_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(LotmMod.MOD_ID, "sequence"));
    public static final ResourceKey<Registry<AcademyAction>> ACADEMY_ACTION_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(LotmMod.MOD_ID, "academy_action"));

    private LotmRegistries() {}

    public static void registerAll(NewRegistryEvent event) {
        event.register(ABILITY_KEY, builder -> builder.simple(Ability.class));
        event.register(PATHWAY_KEY, builder -> builder.simple(Pathway.class));
        event.register(SEQUENCE_KEY, builder -> builder.simple(SequenceDefinition.class));
        event.register(ACADEMY_ACTION_KEY, builder -> builder.simple(AcademyAction.class));
    }
}