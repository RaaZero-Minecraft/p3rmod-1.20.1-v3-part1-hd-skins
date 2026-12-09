package com.p3rmod.item;

import com.p3rmod.capability.PlayerPersonaProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Strega Exclusive Drop: Strega Black Coat (ストレガの黒衣).
 */
public class StregaCoatItem extends ArmorItem {
    public static final ArmorMaterial STREGA_MATERIAL = new ArmorMaterial() {
        @Override public int getDurabilityForType(Type type) { return 650; }
        @Override public int getDefenseForType(Type type) { return 7; }
        @Override public int getEnchantmentValue() { return 20; }
        @Override public net.minecraft.sounds.SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_LEATHER; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.EMPTY; }
        @Override public String getName() { return "p3rmod:strega"; }
        @Override public float getToughness() { return 2.5f; }
        @Override public float getKnockbackResistance() { return 0.1f; }
    };

    public StregaCoatItem(Properties properties) {
        super(STREGA_MATERIAL, Type.CHESTPLATE, properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide && entity instanceof Player player
                && player.getItemBySlot(EquipmentSlot.CHEST) == stack) {
            player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 40, 0, false, false));
            if (player.tickCount % 40 == 0) {
                player.getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(data -> {
                    data.setCurrentSp(data.getCurrentSp() + 2);
                });
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§d[ストレガ限定ドロップ] ストレガの黒衣"));
        tooltip.add(Component.literal("§7装備中は火炎耐性＆2秒ごとにSPが自動回復"));
    }
}
