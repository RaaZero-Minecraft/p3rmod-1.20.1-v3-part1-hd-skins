package com.p3rmod.entity;

import com.p3rmod.P3RMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, P3RMod.MODID);

    public static final RegistryObject<EntityType<PersonaEntity>> PERSONA =
            ENTITY_TYPES.register("persona", () -> EntityType.Builder.of(PersonaEntity::new, MobCategory.MISC)
                    .sized(0.9f, 2.2f)
                    .clientTrackingRange(10)
                    .build(new ResourceLocation(P3RMod.MODID, "persona").toString()));

    public static final RegistryObject<EntityType<ShadowEntity>> SHADOW =
            ENTITY_TYPES.register("shadow", () -> EntityType.Builder.of(ShadowEntity::new, MobCategory.MONSTER)
                    .sized(0.9f, 1.9f)
                    .clientTrackingRange(10)
                    .build(new ResourceLocation(P3RMod.MODID, "shadow").toString()));

    public static final RegistryObject<EntityType<GoldenHandEntity>> GOLDEN_HAND =
            ENTITY_TYPES.register("golden_hand", () -> EntityType.Builder.of(GoldenHandEntity::new, MobCategory.MONSTER)
                    .sized(0.85f, 1.65f)
                    .clientTrackingRange(10)
                    .build(new ResourceLocation(P3RMod.MODID, "golden_hand").toString()));

    public static final RegistryObject<EntityType<BossShadowEntity>> BOSS_SHADOW =
            ENTITY_TYPES.register("boss_shadow", () -> EntityType.Builder.of(BossShadowEntity::new, MobCategory.MONSTER)
                    .sized(2.2f, 4.2f)
                    .clientTrackingRange(12)
                    .build(new ResourceLocation(P3RMod.MODID, "boss_shadow").toString()));

    // 3 Independent Strega Bosses
    public static final RegistryObject<EntityType<TakayaEntity>> TAKAYA =
            ENTITY_TYPES.register("takaya", () -> EntityType.Builder.of(TakayaEntity::new, MobCategory.MONSTER)
                    .sized(0.7f, 1.95f)
                    .clientTrackingRange(10)
                    .build(new ResourceLocation(P3RMod.MODID, "takaya").toString()));

    public static final RegistryObject<EntityType<JinEntity>> JIN =
            ENTITY_TYPES.register("jin", () -> EntityType.Builder.of(JinEntity::new, MobCategory.MONSTER)
                    .sized(0.7f, 1.95f)
                    .clientTrackingRange(10)
                    .build(new ResourceLocation(P3RMod.MODID, "jin").toString()));

    public static final RegistryObject<EntityType<ChidoriEntity>> CHIDORI =
            ENTITY_TYPES.register("chidori", () -> EntityType.Builder.of(ChidoriEntity::new, MobCategory.MONSTER)
                    .sized(0.7f, 1.90f)
                    .clientTrackingRange(10)
                    .build(new ResourceLocation(P3RMod.MODID, "chidori").toString()));

    // 9 Independent Neutral S.E.E.S. Members
    public static final RegistryObject<EntityType<SeesMemberEntity>> SEES_YUKARI = registerSees("sees_yukari", SeesMemberEntity.MemberRole.YUKARI, 0.65f, 1.85f);
    public static final RegistryObject<EntityType<SeesMemberEntity>> SEES_JUNPEI = registerSees("sees_junpei", SeesMemberEntity.MemberRole.JUNPEI, 0.7f, 1.95f);
    public static final RegistryObject<EntityType<SeesMemberEntity>> SEES_AKIHIKO = registerSees("sees_akihiko", SeesMemberEntity.MemberRole.AKIHIKO, 0.7f, 1.95f);
    public static final RegistryObject<EntityType<SeesMemberEntity>> SEES_MITSURU = registerSees("sees_mitsuru", SeesMemberEntity.MemberRole.MITSURU, 0.65f, 1.90f);
    public static final RegistryObject<EntityType<SeesMemberEntity>> SEES_FUUKA = registerSees("sees_fuuka", SeesMemberEntity.MemberRole.FUUKA, 0.65f, 1.80f);
    public static final RegistryObject<EntityType<SeesMemberEntity>> SEES_AIGIS = registerSees("sees_aigis", SeesMemberEntity.MemberRole.AIGIS, 0.65f, 1.85f);
    public static final RegistryObject<EntityType<SeesMemberEntity>> SEES_KOROMARU = registerSees("sees_koromaru", SeesMemberEntity.MemberRole.KOROMARU, 0.7f, 0.95f);
    public static final RegistryObject<EntityType<SeesMemberEntity>> SEES_KEN = registerSees("sees_ken", SeesMemberEntity.MemberRole.KEN, 0.6f, 1.55f);
    public static final RegistryObject<EntityType<SeesMemberEntity>> SEES_SHINJIRO = registerSees("sees_shinjiro", SeesMemberEntity.MemberRole.SHINJIRO, 0.75f, 2.0f);

    private static RegistryObject<EntityType<SeesMemberEntity>> registerSees(String name, SeesMemberEntity.MemberRole role, float w, float h) {
        return ENTITY_TYPES.register(name, () -> EntityType.Builder.<SeesMemberEntity>of(
                        (type, lvl) -> new SeesMemberEntity(type, lvl, role), MobCategory.CREATURE)
                .sized(w, h)
                .clientTrackingRange(10)
                .build(new ResourceLocation(P3RMod.MODID, name).toString()));
    }

    public static void register(IEventBus bus) {
        ENTITY_TYPES.register(bus);
    }
}
