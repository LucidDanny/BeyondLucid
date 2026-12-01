package dev.lucid.lotm.item;

import dev.lucid.lotm.LotmMod;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class LotmCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(BuiltInRegistries.CREATIVE_MODE_TAB, LotmMod.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.lotm"))
            .icon(() -> new ItemStack(LotmItems.BEYONDER_POTION.get()))
            .displayItems((params, output) -> {
                output.accept(LotmItems.BEYONDER_POTION.get());
            })
            .build());

    private LotmCreativeTabs() {}

    public static void register(IEventBus modBus) {
        TABS.register(modBus);
    }
}