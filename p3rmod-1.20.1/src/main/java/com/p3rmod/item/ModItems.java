package com.p3rmod.item;

import com.p3rmod.P3RMod;
import com.p3rmod.entity.ModEntities;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, P3RMod.MODID);

    public static final RegistryObject<Item> EVOKER = ITEMS.register("evoker",
            () -> new EvokerItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> PERSONA_MASK = ITEMS.register("persona_mask",
            () -> new PersonaMaskItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> TARTARUS_KEY = ITEMS.register("tartarus_key",
            () -> new TartarusKeyItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    // Strega Exclusive Drops
    public static final RegistryObject<Item> TAKAYA_REVOLVER = ITEMS.register("takaya_revolver",
            () -> new TakayaRevolverItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> JIN_GRENADE = ITEMS.register("jin_grenade",
            () -> new JinGrenadeItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> REVERSION_ELIXIR = ITEMS.register("reversion_elixir",
            () -> new ReversionElixirItem(new Item.Properties().stacksTo(8).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> STREGA_COAT = ITEMS.register("strega_coat",
            () -> new StregaCoatItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> CHIDORI_SKETCHBOOK = ITEMS.register("chidori_sketchbook",
            () -> new ChidoriSketchbookItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    // Shadow & Boss Spawn Eggs
    public static final RegistryObject<Item> SHADOW_SPAWN_EGG = ITEMS.register("shadow_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.SHADOW, 0x1A1025, 0xFF2244, new Item.Properties()));

    public static final RegistryObject<Item> GOLDEN_HAND_SPAWN_EGG = ITEMS.register("golden_hand_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.GOLDEN_HAND, 0xD4AF37, 0xFFF380, new Item.Properties()));

    public static final RegistryObject<Item> BOSS_SHADOW_SPAWN_EGG = ITEMS.register("boss_shadow_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.BOSS_SHADOW, 0x0A192F, 0x33CCFF, new Item.Properties()));

    // 3 Individual Strega Spawn Eggs
    public static final RegistryObject<Item> TAKAYA_SPAWN_EGG = ITEMS.register("takaya_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.TAKAYA, 0x2B193D, 0xD0D8E8, new Item.Properties()));

    public static final RegistryObject<Item> JIN_SPAWN_EGG = ITEMS.register("jin_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.JIN, 0x1E1E26, 0xFF5522, new Item.Properties()));

    public static final RegistryObject<Item> CHIDORI_SPAWN_EGG = ITEMS.register("chidori_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.CHIDORI, 0x881122, 0xF5F5F5, new Item.Properties()));

    // 9 Individual S.E.E.S. Spawn Eggs
    public static final RegistryObject<Item> YUKARI_SPAWN_EGG = ITEMS.register("yukari_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.SEES_YUKARI, 0xFF88AA, 0x1E2A44, new Item.Properties()));

    public static final RegistryObject<Item> JUNPEI_SPAWN_EGG = ITEMS.register("junpei_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.SEES_JUNPEI, 0x1E2A44, 0x2266CC, new Item.Properties()));

    public static final RegistryObject<Item> AKIHIKO_SPAWN_EGG = ITEMS.register("akihiko_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.SEES_AKIHIKO, 0xD8E0E8, 0xCC2222, new Item.Properties()));

    public static final RegistryObject<Item> MITSURU_SPAWN_EGG = ITEMS.register("mitsuru_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.SEES_MITSURU, 0x991122, 0xF0F0F5, new Item.Properties()));

    public static final RegistryObject<Item> FUUKA_SPAWN_EGG = ITEMS.register("fuuka_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.SEES_FUUKA, 0x22AA88, 0x1E2A44, new Item.Properties()));

    public static final RegistryObject<Item> AIGIS_SPAWN_EGG = ITEMS.register("aigis_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.SEES_AIGIS, 0xF5F5FA, 0xFFD700, new Item.Properties()));

    public static final RegistryObject<Item> KOROMARU_SPAWN_EGG = ITEMS.register("koromaru_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.SEES_KOROMARU, 0xF0F0F5, 0xCC2222, new Item.Properties()));

    public static final RegistryObject<Item> KEN_SPAWN_EGG = ITEMS.register("ken_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.SEES_KEN, 0xDD6622, 0x1E2A44, new Item.Properties()));

    public static final RegistryObject<Item> SHINJIRO_SPAWN_EGG = ITEMS.register("shinjiro_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.SEES_SHINJIRO, 0x2A2226, 0x882233, new Item.Properties()));

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
