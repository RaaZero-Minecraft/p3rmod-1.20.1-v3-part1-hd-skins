package com.p3rmod.item;

import com.p3rmod.P3RMod;
import com.p3rmod.entity.ModEntities;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, P3RMod.MODID);

    public static final RegistryObject<Item> EVOKER = ITEMS.register("evoker", () -> new EvokerItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> PERSONA_MASK = ITEMS.register("persona_mask", () -> new PersonaMaskItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> TARTARUS_KEY = ITEMS.register("tartarus_key", () -> new TartarusKeyItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> TAKAYA_REVOLVER = ITEMS.register("takaya_revolver", () -> new TakayaRevolverItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> JIN_GRENADE = ITEMS.register("jin_grenade", () -> new JinGrenadeItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> REVERSION_ELIXIR = ITEMS.register("reversion_elixir", () -> new ReversionElixirItem(new Item.Properties().stacksTo(8).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> STREGA_COAT = ITEMS.register("strega_coat", () -> new StregaCoatItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> CHIDORI_SKETCHBOOK = ITEMS.register("chidori_sketchbook", () -> new ChidoriSketchbookItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    // Four HP recovery items and four SP recovery items (Soma restores both pools).
    public static final RegistryObject<Item> MEDICINE = recovery("medicine", 8, 0, false, false, false, Rarity.COMMON);
    public static final RegistryObject<Item> MEDICAL_POWDER = recovery("medical_powder", 20, 0, false, false, false, Rarity.UNCOMMON);
    public static final RegistryObject<Item> BEAD = recovery("bead", 0, 0, true, false, false, Rarity.RARE);
    public static final RegistryObject<Item> BEAD_CHAIN = recovery("bead_chain", 0, 0, true, false, true, Rarity.EPIC);
    public static final RegistryObject<Item> SNUFF_SOUL = recovery("snuff_soul", 0, 50, false, false, false, Rarity.COMMON);
    public static final RegistryObject<Item> CHEWING_SOUL = recovery("chewing_soul", 0, 100, false, false, false, Rarity.UNCOMMON);
    public static final RegistryObject<Item> SOUL_FOOD = recovery("soul_food", 0, 200, false, false, false, Rarity.RARE);
    public static final RegistryObject<Item> SOMA = recovery("soma", 0, 0, true, true, false, Rarity.EPIC);

    public static final RegistryObject<Item> SHADOW_FRAGMENT = ITEMS.register("shadow_fragment", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> BLANK_SKILL_CARD = ITEMS.register("blank_skill_card", () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> GROWTH_INCENSE = ITEMS.register("growth_incense", () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> OMNIPOTENT_ORB = ITEMS.register("omnipotent_orb", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
    public static final RegistryObject<Item> VELVET_ROOM_KEY = ITEMS.register("velvet_room_key", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> SEES_ARMBAND = ITEMS.register("sees_armband", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> SHADOW_SPAWN_EGG = ITEMS.register("shadow_spawn_egg", () -> new ForgeSpawnEggItem(ModEntities.SHADOW, 0x1A1025, 0xFF2244, new Item.Properties()));
    public static final RegistryObject<Item> GOLDEN_HAND_SPAWN_EGG = ITEMS.register("golden_hand_spawn_egg", () -> new ForgeSpawnEggItem(ModEntities.GOLDEN_HAND, 0xD4AF37, 0xFFF380, new Item.Properties()));
    public static final RegistryObject<Item> BOSS_SHADOW_SPAWN_EGG = ITEMS.register("boss_shadow_spawn_egg", () -> new ForgeSpawnEggItem(ModEntities.BOSS_SHADOW, 0x0A192F, 0x33CCFF, new Item.Properties()));
    public static final RegistryObject<Item> TAKAYA_SPAWN_EGG = ITEMS.register("takaya_spawn_egg", () -> new ForgeSpawnEggItem(ModEntities.TAKAYA, 0x2B193D, 0xD0D8E8, new Item.Properties()));
    public static final RegistryObject<Item> JIN_SPAWN_EGG = ITEMS.register("jin_spawn_egg", () -> new ForgeSpawnEggItem(ModEntities.JIN, 0x1E1E26, 0xFF5522, new Item.Properties()));
    public static final RegistryObject<Item> CHIDORI_SPAWN_EGG = ITEMS.register("chidori_spawn_egg", () -> new ForgeSpawnEggItem(ModEntities.CHIDORI, 0x881122, 0xF5F5F5, new Item.Properties()));
    public static final RegistryObject<Item> YUKARI_SPAWN_EGG = ITEMS.register("yukari_spawn_egg", () -> new ForgeSpawnEggItem(ModEntities.SEES_YUKARI, 0xFF88AA, 0x1E2A44, new Item.Properties()));
    public static final RegistryObject<Item> JUNPEI_SPAWN_EGG = ITEMS.register("junpei_spawn_egg", () -> new ForgeSpawnEggItem(ModEntities.SEES_JUNPEI, 0x1E2A44, 0x2266CC, new Item.Properties()));
    public static final RegistryObject<Item> AKIHIKO_SPAWN_EGG = ITEMS.register("akihiko_spawn_egg", () -> new ForgeSpawnEggItem(ModEntities.SEES_AKIHIKO, 0xD8E0E8, 0xCC2222, new Item.Properties()));
    public static final RegistryObject<Item> MITSURU_SPAWN_EGG = ITEMS.register("mitsuru_spawn_egg", () -> new ForgeSpawnEggItem(ModEntities.SEES_MITSURU, 0x991122, 0xF0F0F5, new Item.Properties()));
    public static final RegistryObject<Item> FUUKA_SPAWN_EGG = ITEMS.register("fuuka_spawn_egg", () -> new ForgeSpawnEggItem(ModEntities.SEES_FUUKA, 0x22AA88, 0x1E2A44, new Item.Properties()));
    public static final RegistryObject<Item> AIGIS_SPAWN_EGG = ITEMS.register("aigis_spawn_egg", () -> new ForgeSpawnEggItem(ModEntities.SEES_AIGIS, 0xF5F5FA, 0xFFD700, new Item.Properties()));
    public static final RegistryObject<Item> KOROMARU_SPAWN_EGG = ITEMS.register("koromaru_spawn_egg", () -> new ForgeSpawnEggItem(ModEntities.SEES_KOROMARU, 0xF0F0F5, 0xCC2222, new Item.Properties()));
    public static final RegistryObject<Item> KEN_SPAWN_EGG = ITEMS.register("ken_spawn_egg", () -> new ForgeSpawnEggItem(ModEntities.SEES_KEN, 0xDD6622, 0x1E2A44, new Item.Properties()));
    public static final RegistryObject<Item> SHINJIRO_SPAWN_EGG = ITEMS.register("shinjiro_spawn_egg", () -> new ForgeSpawnEggItem(ModEntities.SEES_SHINJIRO, 0x2A2226, 0x882233, new Item.Properties()));

    private static final RegistryObject<Item>[] WEAPONS = new RegistryObject[8];
    private static final RegistryObject<Item>[][] ARMOR = new RegistryObject[8][4];
    private static final String[] TIER_NAMES = {"teberu", "arqa", "yabbashah", "tziah", "harabah", "adamah", "abyss", "lucifer"};
    private static final String[] PARTS = {"helmet", "chestplate", "leggings", "boots"};
    private static final ArmorItem.Type[] TYPES = {ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS};

    static {
        for (int i = 0; i < 8; i++) {
            final int tier = i + 1;
            String weaponName = tier == 8 ? "lucifer_blade" : "tartarus_blade_" + tier;
            int attack = tier * 5;
            WEAPONS[i] = ITEMS.register(weaponName, () -> new SwordItem(new TartarusGearMaterial.WeaponTier(tier), attack, -2.4F,
                    new Item.Properties().rarity(tier >= 6 ? Rarity.EPIC : tier >= 4 ? Rarity.RARE : Rarity.UNCOMMON).fireResistant()));
            for (int p = 0; p < 4; p++) {
                final int part = p;
                String itemName = "tartarus_" + TIER_NAMES[i] + "_" + PARTS[p];
                if (tier == 8) itemName = "lucifer_" + PARTS[p];
                final String registryName = itemName;
                ARMOR[i][p] = ITEMS.register(registryName, () -> new ArmorItem(new TartarusGearMaterial.ArmorTier(tier), TYPES[part],
                        new Item.Properties().rarity(tier >= 6 ? Rarity.EPIC : tier >= 4 ? Rarity.RARE : Rarity.UNCOMMON).fireResistant()));
            }
        }
    }

    private static RegistryObject<Item> recovery(String id, int hp, int sp, boolean fullHp, boolean fullSp, boolean party, Rarity rarity) {
        return ITEMS.register(id, () -> new P3RRecoveryItem(hp, sp, fullHp, fullSp, party,
                new Item.Properties().stacksTo(16).rarity(rarity)));
    }

    public static List<Item> getProgressionGear() {
        List<Item> items = new ArrayList<>();
        for (RegistryObject<Item> weapon : WEAPONS) items.add(weapon.get());
        for (RegistryObject<Item>[] set : ARMOR) for (RegistryObject<Item> piece : set) items.add(piece.get());
        return items;
    }

    public static Item getWeaponForFloor(int floor) {
        return WEAPONS[gearTierForFloor(floor) - 1].get();
    }

    public static Item getArmorForFloor(int floor, int part) {
        return ARMOR[gearTierForFloor(floor) - 1][Math.floorMod(part, 4)].get();
    }

    public static int gearTierForFloor(int floor) {
        return Math.max(1, Math.min(8, 1 + (Math.max(1, floor) - 1) * 8 / 263));
    }

    public static List<Item> getHighGradeBossRecovery() {
        return List.of(SOMA.get(), BEAD_CHAIN.get(), SOUL_FOOD.get());
    }

    public static void register(IEventBus bus) { ITEMS.register(bus); }
}
