package com.p3rmod.block;

import com.p3rmod.P3RMod;
import com.p3rmod.item.ModItems;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, P3RMod.MODID);

    public static final RegistryObject<Block> VELVET_DOOR = registerBlock("velvet_door",
            () -> new VelvetDoorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE)
                    .strength(-1.0f, 3600000.0f).lightLevel(s -> 13).sound(SoundType.AMETHYST)));

    public static final RegistryObject<Block> TARTARUS_STAIRS = registerBlock("tartarus_stairs",
            () -> new TartarusStairsBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN)
                    .strength(-1.0f, 3600000.0f).lightLevel(s -> 14).sound(SoundType.GLASS)));

    public static final RegistryObject<Block> TARTARUS_CLOCK = registerBlock("tartarus_clock",
            () -> new TartarusClockBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD)
                    .strength(-1.0f, 3600000.0f).lightLevel(s -> 15).sound(SoundType.AMETHYST_CLUSTER)));

    public static final RegistryObject<Block> TARTARUS_PORTAL = registerBlock("tartarus_portal",
            () -> new TartarusPortalBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN)
                    .strength(-1.0f, 3600000.0f).lightLevel(s -> 15).sound(SoundType.GLASS)));

    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block) {
        RegistryObject<T> reg = BLOCKS.register(name, block);
        ModItems.ITEMS.register(name, () -> new BlockItem(reg.get(), new Item.Properties().rarity(Rarity.RARE)));
        return reg;
    }

    public static void register(IEventBus bus) { BLOCKS.register(bus); }
}
