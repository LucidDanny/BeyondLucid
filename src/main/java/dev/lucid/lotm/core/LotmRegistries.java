package dev.lucid.lotm.core;

import dev.lucid.lotm.LotmMod;
import dev.lucid.lotm.ability.Ability;
import dev.lucid.lotm.pathway.AcademyAction;
import dev.lucid.lotm.pathway.Pathway;
import dev.lucid.lotm.pathway.SequenceDefinition;
import dev.lucid.lotm.scenario.ScenarioDefinition;
import dev.lucid.lotm.title.TitleDefinition;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;

public final class LotmRegistries {
    public static final ResourceKey<Registry<Ability>> ABILITY_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(LotmMod.MOD_ID, "ability"));
    public static final ResourceKey<Registry<Pathway>> PATHWAY_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(LotmMod.MOD_ID, "pathway"));
    public static final ResourceKey<Registry<SequenceDefinition>> SEQUENCE_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(LotmMod.MOD_ID, "sequence"));
    public static final ResourceKey<Registry<AcademyAction>> ACADEMY_ACTION_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(LotmMod.MOD_ID, "academy_action"));
    public static final ResourceKey<Registry<ScenarioDefinition>> SCENARIO_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(LotmMod.MOD_ID, "scenario"));
    public static final ResourceKey<Registry<TitleDefinition>> TITLE_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(LotmMod.MOD_ID, "title"));

    public static Registry<Ability> ABILITY_REGISTRY;
    public static Registry<ScenarioDefinition> SCENARIO_REGISTRY;
    public static Registry<TitleDefinition> TITLE_REGISTRY;

    private LotmRegistries() {}

    public static void registerAll(NewRegistryEvent event) {
        ABILITY_REGISTRY = event.create(new RegistryBuilder<>(ABILITY_KEY));
        event.create(new RegistryBuilder<>(PATHWAY_KEY));
        event.create(new RegistryBuilder<>(SEQUENCE_KEY));
        event.create(new RegistryBuilder<>(ACADEMY_ACTION_KEY));
        SCENARIO_REGISTRY = event.create(new RegistryBuilder<>(SCENARIO_KEY));
        TITLE_REGISTRY = event.create(new RegistryBuilder<>(TITLE_KEY));
    }
}