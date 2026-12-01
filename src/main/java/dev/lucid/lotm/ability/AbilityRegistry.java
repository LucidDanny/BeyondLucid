package dev.lucid.lotm.ability;

import dev.lucid.lotm.LotmMod;
import dev.lucid.lotm.core.LotmRegistries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class AbilityRegistry {
    public static final DeferredRegister<Ability> ABILITIES =
            DeferredRegister.create(LotmRegistries.ABILITY_KEY, LotmMod.MOD_ID);

    public static final DeferredHolder<Ability, SpiritVisionAbility> SPIRIT_VISION =
            ABILITIES.register("spirit_vision", SpiritVisionAbility::new);

    private AbilityRegistry() {}

    public static void register(IEventBus modBus) {
        ABILITIES.register(modBus);
    }
}