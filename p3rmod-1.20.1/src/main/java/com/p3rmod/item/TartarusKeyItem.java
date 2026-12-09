package com.p3rmod.item;

import com.p3rmod.world.TartarusManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Tartarus Return Key (タルタロスの帰還鍵).
 * Obtained upon entering Tartarus; right-clicking inside Tartarus returns the player to the Overworld.
 */
public class TartarusKeyItem extends Item {
    public TartarusKeyItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            if (TartarusManager.isInTartarus(level)) {
                TartarusManager.exitTartarus(sp);
            } else {
                sp.displayClientMessage(Component.literal("§7この鍵はタルタロス内部で使用すると現実世界へ帰還できます。"), true);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§b[タルタロス専用アイテム] タルタロスの帰還鍵"));
        tooltip.add(Component.literal("§7タルタロス内部で右クリックすると元の世界へ帰還します"));
    }
}
