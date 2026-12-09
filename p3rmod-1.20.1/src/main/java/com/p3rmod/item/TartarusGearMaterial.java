package com.p3rmod.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Items;

public final class TartarusGearMaterial {
    private TartarusGearMaterial() {}
    public record WeaponTier(int tier) implements Tier {
        @Override public int getUses() { return 180 + tier * 120; }
        @Override public float getSpeed() { return 4.0F + tier * 0.15F; }
        @Override public float getAttackDamageBonus() { return 0.0F; }
        @Override public int getLevel() { return Math.min(4, 1 + tier / 2); }
        @Override public int getEnchantmentValue() { return 12 + tier * 2; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.of(Items.NETHERITE_INGOT); }
    }
    public record ArmorTier(int tier) implements net.minecraft.world.item.ArmorMaterial {
        @Override public int getDurabilityForType(ArmorItem.Type type) { int base = switch (type) { case HELMET -> 11; case CHESTPLATE -> 16; case LEGGINGS -> 15; case BOOTS -> 13; }; return base * (15 + tier * 5); }
        @Override public int getDefenseForType(ArmorItem.Type type) { return tier * 5; }
        @Override public int getEnchantmentValue() { return 10 + tier * 2; }
        @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_NETHERITE; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.of(Items.NETHERITE_INGOT); }
        @Override public String getName() { return "p3rmod:tartarus_armor_tier_" + tier; }
        @Override public float getToughness() { return tier * 0.5F; }
        @Override public float getKnockbackResistance() { return tier * 0.0125F; }
    }
}
