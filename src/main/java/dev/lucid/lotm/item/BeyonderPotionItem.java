package dev.lucid.lotm.item;

import dev.lucid.lotm.LotmMod;
import dev.lucid.lotm.network.SyncPlayerStatePacket;
import dev.lucid.lotm.state.PlayerState;
import dev.lucid.lotm.state.PlayerStateProvider;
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
            stack.shrink(1);
            if (player instanceof ServerPlayer serverPlayer) {
                SyncPlayerStatePacket.send(serverPlayer);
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