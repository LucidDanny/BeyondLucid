package dev.lucid.lotm;

import com.mojang.logging.LogUtils;
import dev.lucid.lotm.ability.AbilityEngine;
import dev.lucid.lotm.ability.AbilityRegistry;
import dev.lucid.lotm.client.LotmModClient;
import dev.lucid.lotm.core.LotmConfig;
import dev.lucid.lotm.core.LotmRegistries;
import dev.lucid.lotm.item.LotmCreativeTabs;
import dev.lucid.lotm.item.LotmItems;
import dev.lucid.lotm.network.LotmPackets;
import dev.lucid.lotm.scenario.ScenarioRegistry;
import dev.lucid.lotm.state.PlayerStateProvider;
import dev.lucid.lotm.state.PlayerTickHandler;
import dev.lucid.lotm.title.TitleRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import org.slf4j.Logger;

@Mod(LotmMod.MOD_ID)
public final class LotmMod {
    public static final String MOD_ID = "lotm";
    public static final Logger LOGGER = LogUtils.getLogger();

    public LotmMod(IEventBus modBus, ModContainer modContainer) {
        LotmConfig.register(modContainer);

        // Custom registries (Ability, Pathway, SequenceDefinition, AcademyAction).
        modBus.addListener(NewRegistryEvent.class, event -> LotmRegistries.registerAll(event));

        // Deferred registers.
        LotmItems.register(modBus);
        LotmCreativeTabs.register(modBus);
        PlayerStateProvider.register(modBus);
        AbilityRegistry.register(modBus);
        ScenarioRegistry.register(modBus);
        TitleRegistry.register(modBus);
        LotmPackets.register(modBus);

        NeoForge.EVENT_BUS.addListener(PlayerTickHandler::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(AbilityEngine::tickServer);

        modBus.addListener(FMLCommonSetupEvent.class, event -> {
            LOGGER.info("LOTM common setup complete");
        });

        // Client-only setup (safe: class loads only on client).
        if (FMLEnvironment.dist == Dist.CLIENT) {
            LotmModClient.register(modBus);
        }
    }
}
