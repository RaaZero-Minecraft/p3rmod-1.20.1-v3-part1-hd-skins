package com.p3rmod.entity;

import com.p3rmod.core.ElementType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import javax.annotation.Nullable;

/**
 * 13-Tier Enemy Shadow with Tartarus Floor Scaling (1F - 100F).
 */
public class ShadowEntity extends Monster implements GeoEntity {
    private static final EntityDataAccessor<Integer> TIER =
            SynchedEntityData.defineId(ShadowEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TARTARUS_FLOOR =
            SynchedEntityData.defineId(ShadowEntity.class, EntityDataSerializers.INT);

    private static final ElementType[] WEAK_ROTATION = {
            ElementType.FIRE, ElementType.ICE, ElementType.ELEC, ElementType.WIND,
            ElementType.LIGHT, ElementType.DARK, ElementType.SLASH, ElementType.STRIKE
    };

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int spellCooldown = 60;

    public ShadowEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.FOLLOW_RANGE, 28.0D)
                .add(Attributes.ARMOR, 2.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(TIER, 1);
        this.entityData.define(TARTARUS_FLOOR, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15D, false));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public int getTier() {
        return this.entityData.get(TIER);
    }

    public int getTartarusFloor() {
        return this.entityData.get(TARTARUS_FLOOR);
    }

    public void setTier(int tier) {
        setTierAndFloor(tier, getTartarusFloor());
    }

    public void setTierAndFloor(int tier, int floor) {
        int clampedTier = Math.max(1, Math.min(13, tier));
        int clampedFloor = Math.max(0, Math.min(100, floor));
        this.entityData.set(TIER, clampedTier);
        this.entityData.set(TARTARUS_FLOOR, clampedFloor);
        applyStats(clampedTier, clampedFloor);
    }

    private void applyStats(int tier, int floor) {
        double floorMult = floor > 0 ? (1.0 + (floor * 0.025)) : 1.0;
        double hp = (24.0 + (tier * 18.0) + (tier >= 10 ? (tier - 9) * 45.0 : 0.0)) * floorMult;
        double atk = (3.5 + (tier * 1.4)) * (1.0 + (floor * 0.015));
        double armor = Math.min(24.0, (tier * 1.3) + (floor * 0.08));
        double speed = Math.min(0.38, 0.26 + (tier * 0.006));

        if (this.getAttribute(Attributes.MAX_HEALTH) != null) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(hp);
            this.setHealth((float) hp);
        }
        if (this.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
            this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(atk);
        }
        if (this.getAttribute(Attributes.ARMOR) != null) {
            this.getAttribute(Attributes.ARMOR).setBaseValue(armor);
        }
        if (this.getAttribute(Attributes.MOVEMENT_SPEED) != null) {
            this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(speed);
        }
        this.xpReward = 10 + tier * 5 + floor;
        String floorTag = floor > 0 ? ("§b" + floor + "F ") : "";
        this.setCustomName(Component.literal(floorTag + "§5シャドウ §7[Tier " + tier + " / 弱点:" + getWeakness().getJapaneseName() + "]"));
        this.setCustomNameVisible(true);
        this.refreshDimensions();
    }

    public ElementType getWeakness() {
        return WEAK_ROTATION[(getTier() + (this.getId() & 7)) % WEAK_ROTATION.length];
    }

    public ElementType getResistance() {
        return WEAK_ROTATION[(getTier() + 3) % WEAK_ROTATION.length];
    }

    public float getScaleMultiplier() {
        return 0.85f + (getTier() * 0.075f);
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return super.getDimensions(pose).scale(getScaleMultiplier());
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (TIER.equals(key)) {
            this.refreshDimensions();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.isAlive()) {
            int tier = getTier();
            if (this.tickCount % 6 == 0 && this.level() instanceof ServerLevel sl) {
                sl.sendParticles(tier >= 10 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.SMOKE,
                        this.getX(), this.getY() + 0.8, this.getZ(), 2, 0.3, 0.5, 0.3, 0.01);
            }
            if (tier >= 4 && this.getTarget() != null) {
                spellCooldown--;
                if (spellCooldown <= 0 && this.distanceTo(this.getTarget()) < 14.0) {
                    spellCooldown = Math.max(35, 110 - tier * 5);
                    LivingEntity target = this.getTarget();
                    float floorBonus = 1.0f + (getTartarusFloor() * 0.012f);
                    target.hurt(this.damageSources().magic(), (2.0f + tier * 0.85f) * floorBonus);
                    if (this.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.WITCH, target.getX(), target.getY() + 1.0, target.getZ(), 15, 0.4, 0.5, 0.4, 0.05);
                    }
                }
            }
        }
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
        RandomSource rand = level.getRandom();
        int roll = rand.nextInt(100);
        int chosenTier;
        if (roll < 35) chosenTier = 1 + rand.nextInt(3);
        else if (roll < 65) chosenTier = 4 + rand.nextInt(3);
        else if (roll < 85) chosenTier = 7 + rand.nextInt(3);
        else if (roll < 96) chosenTier = 10 + rand.nextInt(3);
        else chosenTier = 13;
        setTier(chosenTier);
        return data;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("ShadowTier", getTier());
        tag.putInt("TartarusFloor", getTartarusFloor());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        int t = tag.contains("ShadowTier") ? tag.getInt("ShadowTier") : 1;
        int f = tag.contains("TartarusFloor") ? tag.getInt("TartarusFloor") : 0;
        setTierAndFloor(t, f);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 4, state -> {
            if (state.isMoving()) {
                return state.setAndContinue(RawAnimation.begin().thenLoop("walk"));
            }
            return state.setAndContinue(RawAnimation.begin().thenLoop("idle"));
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
