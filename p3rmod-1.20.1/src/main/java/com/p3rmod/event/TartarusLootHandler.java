package com.p3rmod.event;

import com.p3rmod.P3RMod;
import com.p3rmod.item.ModItems;
import com.p3rmod.world.TartarusManager;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = P3RMod.MODID)
public final class TartarusLootHandler {
    private TartarusLootHandler() {}

    @SubscribeEvent
    public static void onFloorLootTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide
                || !(event.player instanceof ServerPlayer player) || player.tickCount % 40 != 0
                || !TartarusManager.isInTartarus(player.level())) return;
        player.getCapability(com.p3rmod.capability.PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(data -> {
            int floor = data.getCurrentTartarusFloor();
            String marker = "p3r_loot_chest_floor_" + floor;
            if (player.getPersistentData().getBoolean(marker) || !(player.level() instanceof ServerLevel level)) return;
            int cx = TartarusManager.getArenaCenterX(player);
            BlockPos pos = new BlockPos(cx + 13, 65, 13);
            if (!level.getBlockState(pos).canBeReplaced()) pos = new BlockPos(cx + 15, 65, 15);
            level.setBlock(pos, Blocks.CHEST.defaultBlockState(), 3);
            if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
                fillChest(chest, floor, level);
                player.getPersistentData().putBoolean(marker, true);
                player.sendSystemMessage(Component.literal("§6[宝箱] 第" + floor + "階の宝箱を見つけた。"));
            }
        });
    }

    private static void fillChest(ChestBlockEntity chest, int floor, ServerLevel level) {
        int amount = 1 + level.random.nextInt(5);
        for (int i = 0; i < amount; i++) chest.setItem(level.random.nextInt(chest.getContainerSize()), medicine(level));
        if (level.random.nextFloat() < 0.15F) chest.setItem(level.random.nextInt(27), new ItemStack(ModItems.getWeaponForFloor(floor)));
        if (level.random.nextFloat() < 0.15F) chest.setItem(level.random.nextInt(27), new ItemStack(ModItems.getArmorForFloor(floor, level.random.nextInt(4))));
        chest.setChanged();
    }

    private static ItemStack medicine(ServerLevel level) {
        return switch (level.random.nextInt(8)) {
            case 0, 1, 2 -> new ItemStack(ModItems.MEDICINE.get(), 1 + level.random.nextInt(2));
            case 3, 4 -> new ItemStack(ModItems.MEDICAL_POWDER.get());
            case 5 -> new ItemStack(ModItems.SNUFF_SOUL.get(), 1 + level.random.nextInt(2));
            case 6 -> new ItemStack(ModItems.CHEWING_SOUL.get());
            default -> new ItemStack(ModItems.SOUL_FOOD.get());
        };
    }

    @SubscribeEvent
    public static void onBossDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof com.p3rmod.entity.BossShadowEntity)) return;
        List<Item> rewards = ModItems.getHighGradeBossRecovery();
        for (int i = 0; i < 2; i++) {
            Item item = rewards.get(event.getEntity().getRandom().nextInt(rewards.size()));
            event.getDrops().add(new ItemEntity(event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY() + 0.5,
                    event.getEntity().getZ(), new ItemStack(item)));
        }
    }
}
