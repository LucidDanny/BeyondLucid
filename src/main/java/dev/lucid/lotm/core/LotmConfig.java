package dev.lucid.lotm.core;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class LotmConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue ENABLE_MADNESS = BUILDER
            .comment("Enable the Madness / loss-of-control system")
            .define("enableMadness", true);

    public static final ModConfigSpec.DoubleValue SPIRITUALITY_REGEN = BUILDER
            .comment("Spirituality regenerated per second while resting")
            .defineInRange("spiritualityRegen", 1.0, 0.0, 100.0);

    public static final ModConfigSpec.IntValue PARTICLE_BUDGET = BUILDER
            .comment("Max live particles per client from LOTM effects")
            .defineInRange("particleBudget", 4000, 500, 20000);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private LotmConfig() {}

    public static void register(ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, SPEC);
    }
}