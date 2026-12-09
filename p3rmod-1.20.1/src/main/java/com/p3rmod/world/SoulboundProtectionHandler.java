package com.p3rmod.world;

import com.p3rmod.P3RMod;
import com.p3rmod.capability.PlayerPersonaProvider;
import com.p3rmod.entity.BossShadowEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = P3RMod.MODID)
public class SoulboundProtectionHandler {
    private static final Map<UUID, java.util.List<ItemStack>> RESPawnCache = new HashMap<>();

    public static boolean isSoulbound(ItemStack stack) {
        return SoulboundProtectionHandler.isProtected(stack);
    }

    public static boolean isProtected(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return stack.is(com.p3rmod.item.ModItems.EVOKER.get())
                || stack.is(com.p3rmod.item.ModItems.PERSONA_MASK.get())
                || stack.is(com.p3rmod.item.ModItems.TARTARUS_KEY.get())
                || stack.is(com.p3rmod.item.ModItems.STREGA_COAT.get())
                || stack.is(com.p3rmod.item.ModItems.CHIDORI_SKETCHBOOK.get())
                || stack.is(com.p3rmod.item.ModItems.TAKAYA_REVOLVER.get())
                || stack.is(com.p3rmod.item.ModItems.JIN_GRENADE.get())
                || stack.is(com.p3rmod.item.ModItems.REVERSION_ELIXIR.get());
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        java.util.List<ItemStack> protectedStacks = new java.util.ArrayList<>();

        event.getDrops().removeIf(drop -> {
            ItemStack stack = drop.getItem();
            if (isProtected(stack)) {
                protectedStacks.add(stack.copy());
                return true;
            }
            return false;
        });

        for (ItemStack stack : player.getInventory().items) {
            if (!stack.isEmpty() && isProtected(stack)) protectedStacks.add(stack.copy());
        }
        for (ItemStack stack : player.getInventory().armor) {
            if (!stack.isEmpty() && isProtected(stack)) protectedStacks.add(stack.copy());
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (!stack.isEmpty() && isProtected(stack)) protectedStacks.add(stack.copy());
        }

        if (!protectedStacks.isEmpty()) RESPawnCache.put(player.getUUID(), protectedStacks);
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        java.util.List<ItemStack> stacks = RESPawnCache.remove(player.getUUID());
        if (stacks == null) return;
        for (ItemStack stack : stacks) {
            if (!hasMatchingItem(player, stack)) {
                if (!player.getInventory().add(stack.copy())) {
                    player.drop(stack.copy(), false);
                }
            }
        }
    }

    private static boolean hasMatchingItem(ServerPlayer player, ItemStack target) {
        for (ItemStack stack : player.getInventory().items) {
            if (!stack.isEmpty() && ItemStack.isSameItemSameTags(stack, target)) return true;
        }
        return false;
    }

    @SubscribeEvent
    public static void onNyxDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof BossShadowEntity boss)) return;
        if (boss.getBossType() != BossShadowEntity.BossType.NYX_AVATAR) return;
        if (!(boss.level() instanceof ServerLevel level)) return;
        if (level.getServer() == null) return;
        P3RWorldSavedData.get(level.getServer().overworld()).sealDarkHour();
        DarkHourFogHandler.sealDarkHour(level.getServer().overworld());
    }
}
