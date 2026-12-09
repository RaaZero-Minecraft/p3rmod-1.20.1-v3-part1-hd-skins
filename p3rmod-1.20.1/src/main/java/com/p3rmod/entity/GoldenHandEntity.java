package com.p3rmod.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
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
 * Rare Golden Hand (宝物シャドウ / 金色の手).
 * Flees quickly from players, drops NO items, and awards massive Persona EXP ONLY!
 */
public class GoldenHandEntity extends Monster implements GeoEntity {
    private static final EntityDataAccessor<Integer> RANK =
            SynchedEntityData.defineId(GoldenHandEntity.class, EntityDataSerializers.INT);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int fleeTicks = 0;

    public GoldenHandEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 0; // Grants pure Persona EXP on death
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 45.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.42D)
                .add(Attributes.ATTACK_DAMAGE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.ARMOR, 10.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(RANK, 1);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Player.class, 18.0F, 1.35D, 1.65D));
        this.goalSelector.addGoal(2, new PanicGoal(this, 1.55D));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
    }

    public int getRank() {
        return this.entityData.get(RANK);
    }

    public void setRank(int rank) {
        int clamped = Math.max(1, Math.min(13, rank));
        this.entityData.set(RANK, clamped);
        double hp = 30.0 + (clamped * 12.0);
        if (this.getAttribute(Attributes.MAX_HEALTH) != null) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(hp);
            this.setHealth((float) hp);
        }
        this.setCustomName(Component.literal("§6§l金色の手 §e[Rank " + clamped + " / 大量経験値]"));
        this.setCustomNameVisible(true);
    }

    public int getPersonaExpReward() {
        return 2500 + (getRank() * 450);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.isAlive()) {
            if (this.tickCount % 4 == 0 && this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.WAX_ON, this.getX(), this.getY() + 0.9, this.getZ(), 4, 0.4, 0.5, 0.4, 0.02);
                sl.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 1.1, this.getZ(), 1, 0.3, 0.4, 0.3, 0.01);
            }
            Player nearest = this.level().getNearestPlayer(this, 16.0);
            if (nearest != null) {
                fleeTicks++;
                // Escapes after 60 seconds if not defeated and not persistence-locked
                if (fleeTicks > 1200 && !this.isPersistenceRequired() && this.level() instanceof ServerLevel sl) {
                    sl.playSound(null, this.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0f, 1.4f);
                    sl.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.8, this.getZ(), 25, 0.5, 0.5, 0.5, 0.08);
                    this.discard();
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
        setRank(1 + rand.nextInt(13));
        return data;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("GoldenHandRank", getRank());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("GoldenHandRank")) {
            setRank(tag.getInt("GoldenHandRank"));
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 3, state -> {
            if (state.isMoving()) {
                return state.setAndContinue(RawAnimation.begin().thenLoop("flee"));
            }
            return state.setAndContinue(RawAnimation.begin().thenLoop("idle"));
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
