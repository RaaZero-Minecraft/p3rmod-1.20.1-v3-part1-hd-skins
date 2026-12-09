package com.p3rmod;

import com.p3rmod.block.ModBlocks;
import com.p3rmod.command.P3RCommand;
import com.p3rmod.core.PersonaSpecies;
import com.p3rmod.entity.*;
import com.p3rmod.item.ModItems;
import com.p3rmod.item.PersonaMaskItem;
import com.p3rmod.network.ModNetwork;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import software.bernie.geckolib.GeckoLib;

@Mod(P3RMod.MODID)
public class P3RMod {
    public static final String MODID = "p3rmod";

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final RegistryObject<CreativeModeTab> P3R_TAB = CREATIVE_TABS.register("p3r_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.literal("Persona 3 Reload Mod"))
                    .icon(() -> new ItemStack(ModItems.EVOKER.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.EVOKER.get());
                        output.accept(ModItems.TARTARUS_KEY.get());
                        output.accept(ModBlocks.VELVET_DOOR.get());
                        output.accept(ModBlocks.TARTARUS_STAIRS.get());
                        output.accept(ModBlocks.TARTARUS_CLOCK.get());

                        output.accept(ModItems.TAKAYA_REVOLVER.get());
                        output.accept(ModItems.JIN_GRENADE.get());
                        output.accept(ModItems.REVERSION_ELIXIR.get());
                        output.accept(ModItems.STREGA_COAT.get());
                        output.accept(ModItems.CHIDORI_SKETCHBOOK.get());

                        // Spawn Eggs
                        output.accept(ModItems.SHADOW_SPAWN_EGG.get());
                        output.accept(ModItems.GOLDEN_HAND_SPAWN_EGG.get());
                        output.accept(ModItems.BOSS_SHADOW_SPAWN_EGG.get());
                        output.accept(ModItems.TAKAYA_SPAWN_EGG.get());
                        output.accept(ModItems.JIN_SPAWN_EGG.get());
                        output.accept(ModItems.CHIDORI_SPAWN_EGG.get());
                        output.accept(ModItems.YUKARI_SPAWN_EGG.get());
                        output.accept(ModItems.JUNPEI_SPAWN_EGG.get());
                        output.accept(ModItems.AKIHIKO_SPAWN_EGG.get());
                        output.accept(ModItems.MITSURU_SPAWN_EGG.get());
                        output.accept(ModItems.FUUKA_SPAWN_EGG.get());
                        output.accept(ModItems.AIGIS_SPAWN_EGG.get());
                        output.accept(ModItems.KOROMARU_SPAWN_EGG.get());
                        output.accept(ModItems.KEN_SPAWN_EGG.get());
                        output.accept(ModItems.SHINJIRO_SPAWN_EGG.get());

                        // ALL 31 Persona Masks into Creative Tab & JEI
                        for (PersonaSpecies species : PersonaSpecies.values()) {
                            output.accept(PersonaMaskItem.createForSpecies(species, species.getBaseLevel()));
                        }
                    })
                    .build());

    public P3RMod() {
        GeckoLib.initialize();
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModEntities.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerAttributes);
        modEventBus.addListener(this::registerSpawnPlacements);

        MinecraftForge.EVENT_BUS.addListener(this::onRegisterCommands);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::register);
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.PERSONA.get(), PersonaEntity.createAttributes().build());
        event.put(ModEntities.SHADOW.get(), ShadowEntity.createAttributes().build());
        event.put(ModEntities.GOLDEN_HAND.get(), GoldenHandEntity.createAttributes().build());
        event.put(ModEntities.BOSS_SHADOW.get(), BossShadowEntity.createAttributes().build());
        event.put(ModEntities.TAKAYA.get(), TakayaEntity.createAttributes().build());
        event.put(ModEntities.JIN.get(), JinEntity.createAttributes().build());
        event.put(ModEntities.CHIDORI.get(), ChidoriEntity.createAttributes().build());

        event.put(ModEntities.SEES_YUKARI.get(), SeesMemberEntity.createAttributes().build());
        event.put(ModEntities.SEES_JUNPEI.get(), SeesMemberEntity.createAttributes().build());
        event.put(ModEntities.SEES_AKIHIKO.get(), SeesMemberEntity.createAttributes().build());
        event.put(ModEntities.SEES_MITSURU.get(), SeesMemberEntity.createAttributes().build());
        event.put(ModEntities.SEES_FUUKA.get(), SeesMemberEntity.createAttributes().build());
        event.put(ModEntities.SEES_AIGIS.get(), SeesMemberEntity.createAttributes().build());
        event.put(ModEntities.SEES_KOROMARU.get(), SeesMemberEntity.createAttributes().build());
        event.put(ModEntities.SEES_KEN.get(), SeesMemberEntity.createAttributes().build());
        event.put(ModEntities.SEES_SHINJIRO.get(), SeesMemberEntity.createAttributes().build());
    }

    private void registerSpawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(ModEntities.SHADOW.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModEntities.GOLDEN_HAND.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    private void onRegisterCommands(RegisterCommandsEvent event) {
        P3RCommand.register(event.getDispatcher());
    }
}
