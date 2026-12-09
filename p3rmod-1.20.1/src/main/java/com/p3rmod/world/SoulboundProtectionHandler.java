package com.p3rmod.world;

import com.p3rmod.item.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class SoulboundProtectionHandler {
    public static boolean isSoulbound(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return stack.is(ModItems.EVOKER.get())
                || stack.is(ModItems.TARTARUS_KEY.get())
                || stack.is(ModItems.STREGA_COAT.get())
                || stack.is(ModItems.CHIDORI_SKETCHBOOK.get())
                || stack.is(ModItems.TAKAYA_REVOLVER.get())
                || stack.is(ModItems.JIN_GRENADE.get());
    }

    public static void restoreToPlayer(ServerPlayer player) {
        if (!hasItem(player, ModItems.EVOKER.get())) {
            player.getInventory().add(new ItemStack(ModItems.EVOKER.get()));
        }
        if (!hasItem(player, ModItems.TARTARUS_KEY.get())) {
            player.getInventory().add(new ItemStack(ModItems.TARTARUS_KEY.get()));
        }
    }

    private static boolean hasItem(ServerPlayer player, net.minecraft.world.item.Item item) {
        for (ItemStack stack : player.getInventory().items) {
            if (!stack.isEmpty() && stack.is(item)) return true;
        }
        return false;
    }
}
