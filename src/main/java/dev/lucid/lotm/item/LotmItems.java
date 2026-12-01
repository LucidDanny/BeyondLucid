package dev.lucid.lotm.item;

import dev.lucid.lotm.LotmMod;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class LotmItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ITEMS, LotmMod.MOD_ID);

    public static final Item BEYONDER_POTION = ITEMS.register("beyonder_potion",
            () -> new BeyonderPotionItem(new Item.Properties()));

    private LotmItems() {}

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }
}