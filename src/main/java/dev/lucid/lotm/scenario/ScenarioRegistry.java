package dev.lucid.lotm.scenario;

import dev.lucid.lotm.LotmMod;
import dev.lucid.lotm.core.LotmRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ScenarioRegistry {
    public static final DeferredRegister<ScenarioDefinition> SCENARIOS =
            DeferredRegister.create(LotmRegistries.SCENARIO_KEY, LotmMod.MOD_ID);

    public static final DeferredHolder<ScenarioDefinition, ScenarioDefinition> FIRST_VISION =
            SCENARIOS.register("first_vision", () -> new ScenarioDefinition(
                    ResourceLocation.fromNamespaceAndPath(LotmMod.MOD_ID, "first_vision"),
                    "scenario.lotm.first_vision.name",
                    "scenario.lotm.first_vision.objective",
                    600, 5, 10.0F));

    private ScenarioRegistry() {}

    public static void register(IEventBus modBus) {
        SCENARIOS.register(modBus);
    }
}