package dev.lucid.lotm.title;

import dev.lucid.lotm.LotmMod;
import dev.lucid.lotm.core.LotmRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class TitleRegistry {
    public static final DeferredRegister<TitleDefinition> TITLES =
            DeferredRegister.create(LotmRegistries.TITLE_KEY, LotmMod.MOD_ID);

    public static final DeferredHolder<TitleDefinition, TitleDefinition> SEER =
            TITLES.register("seer", () -> new TitleDefinition(
                    ResourceLocation.fromNamespaceAndPath(LotmMod.MOD_ID, "seer"),
                    "title.lotm.seer.name", "title.lotm.seer.desc", 10.0F));

    public static final DeferredHolder<TitleDefinition, TitleDefinition> FIRST_VISION =
            TITLES.register("first_vision", () -> new TitleDefinition(
                    ResourceLocation.fromNamespaceAndPath(LotmMod.MOD_ID, "first_vision"),
                    "title.lotm.first_vision.name", "title.lotm.first_vision.desc", 5.0F));

    public static final DeferredHolder<TitleDefinition, TitleDefinition> ROLE_ACTOR =
            TITLES.register("role_actor", () -> new TitleDefinition(
                    ResourceLocation.fromNamespaceAndPath(LotmMod.MOD_ID, "role_actor"),
                    "title.lotm.role_actor.name", "title.lotm.role_actor.desc", 5.0F));

    private TitleRegistry() {}

    public static void register(IEventBus modBus) {
        TITLES.register(modBus);
    }
}