package dev.lucid.lotm.ability;

import net.minecraft.resources.ResourceLocation;

public interface Ability {
    ResourceLocation id();

    String nameKey();

    ActivationType activation();

    float spiritualityCost();

    int cooldownTicks();

    int windupTicks();

    int recoveryTicks();

    void resolve(AbilityContext ctx);
}