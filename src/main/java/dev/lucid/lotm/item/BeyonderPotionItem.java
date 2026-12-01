package dev.lucid.lotm.item;

import dev.lucid.lotm.LotmMod;
import dev.lucid.lotm.ability.AbilityRegistry;
import dev.lucid.lotm.network.SyncPlayerStatePacket;
import dev.lucid.lotm.network.SyncProgressPacket;
import dev.lucid.lotm.scenario.ScenarioManager;
import dev.lucid.lotm.scenario.ScenarioRegistry;
import dev.lucid.lotm.state.PlayerState;
import dev.lucid.lotm.state.PlayerStateProvider;
import dev.lucid.lotm.state.ProgressData;
import dev.lucid.lotm.title.TitleManager;
import dev.lucid.lotm.title.TitleRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class BeyonderPotionItem extends Item {
    private static final ResourceLocation FOOL = ResourceLocation.fromNamespaceAndPath(LotmMod.MOD_ID, "fool");

    public BeyonderPotionItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            PlayerState current = player.getData(PlayerStateProvider.type());
            if (current.isBeyonder()) {
                player.displayClientMessage(Component.translatable("item.lotm.beyonder_potion.already"), true);
                return InteractionResultHolder.fail(stack);
            }
            PlayerState next = new PlayerState(FOOL, 9, 100.0F, 100.0F, 0.0F, 0.0F, current.mastery());
            player.setData(PlayerStateProvider.type(), next);

            // Non-canon starter kit: equip Spirit Vision in slot 0, grant the Seer title,
            // and start the "First Vision" tutorial scenario.
            ProgressData progress = player.getData(PlayerStateProvider.progressType());
            progress = progress.equip(0, AbilityRegistry.SPIRIT_VISION.getId());
            player.setData(PlayerStateProvider.progressType(), progress);
            if (player instanceof ServerPlayer serverPlayer) {
                TitleManager.grant(serverPlayer, TitleRegistry.SEER.getId());
                ScenarioManager.start(serverPlayer, ScenarioRegistry.FIRST_VISION.getId());
            }

            stack.shrink(1);
            if (player instanceof ServerPlayer serverPlayer) {
                SyncPlayerStatePacket.send(serverPlayer);
                SyncProgressPacket.send(serverPlayer);
            }
            player.displayClientMessage(Component.translatable("item.lotm.beyonder_potion.drink"), true);
            return InteractionResultHolder.success(stack);
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.lotm.beyonder_potion.tooltip"));
    }
}