package dev.lucid.lotm.ability;

import dev.lucid.lotm.LotmMod;
import dev.lucid.lotm.audio.AudioFacade;
import dev.lucid.lotm.scenario.ScenarioManager;
import dev.lucid.lotm.title.TitleManager;
import dev.lucid.lotm.title.TitleRegistry;
import dev.lucid.lotm.vfx.VfxFacade;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Reference Seer ability: a short-range spirit sight that reveals the unseen (P2 minimal). */
public final class SpiritVisionAbility implements Ability {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(LotmMod.MOD_ID, "spirit_vision");

    @Override
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public String nameKey() {
        return "ability.lotm.spirit_vision.name";
    }

    @Override
    public ActivationType activation() {
        return ActivationType.PRESS;
    }

    @Override
    public float spiritualityCost() {
        return 15.0F;
    }

    @Override
    public int cooldownTicks() {
        return 60;
    }

    @Override
    public int windupTicks() {
        return 5;
    }

    @Override
    public int recoveryTicks() {
        return 5;
    }

    @Override
    public void resolve(AbilityContext ctx) {
        VfxFacade.get().play("spirit_vision", ctx.origin(), ctx.direction(), 0, 1.0F);
        AudioFacade.get().play(ctx.level(), ctx.origin(), "minecraft:block.amethyst_block.chime");
        ctx.caster().displayClientMessage(Component.translatable("ability.lotm.spirit_vision.activate"), true);
        ScenarioManager.onSpiritVision(ctx.caster());
        TitleManager.grant(ctx.caster(), TitleRegistry.FIRST_VISION.getId());
    }
}