package com.p3rmod.entity;

import com.p3rmod.core.ElementType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;

/**
 * Full Moon / Tartarus Boss Shadows.
 * Drops NO items; instead awards 5x+ (6x-8x) Persona EXP!
 */
public class BossShadowEntity extends Monster implements GeoEntity {
    public enum BossType {
        PRIESTESS("priestess", "大型シャドウ：女教皇 (Priestess)", 320.0, 11.0, ElementType.FIRE, 1800),
        EMPEROR("emperor", "大型シャドウ：皇帝 (Emperor)", 480.0, 14.0, ElementType.WIND, 3200),
        HANGED_MAN("hanged_man", "大型シャドウ：刑死者 (Hanged Man)", 650.0, 17.0, ElementType.LIGHT, 5000),
        NYX_AVATAR("nyx_avatar", "ニュクス・アバター (Nyx Avatar)", 1000.0, 22.0, ElementType.ALMIGHTY, 9500);

        public final String id;
        public final String title;
        public final double hp;
        public final double atk;
        public final ElementType weakness;
        public final int personaExpReward; // 6x-8x normal Shadow EXP

        BossType(String id, String title, double hp, double atk, ElementType weakness, int personaExpReward) {
            this.id = id;
            this.title = title;
            this.hp = hp;
            this.atk = atk;
            this.weakness = weakness;
            this.personaExpReward = personaExpReward;
        }

        public static BossType byId(String id) {
            for (BossType b : values()) {
                if (b.id.equalsIgnoreCase(id)) return b;
            }
            return PRIESTESS;
        }
    }

    private static final EntityDataAccessor<String> BOSS_TYPE =
            SynchedEntityData.defineId(BossShadowEntity.class, EntityDataSerializers.STRING);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.literal("大型シャドウ"), BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.PROGRESS);
    private int specialAttackTimer = 80;

    public BossShadowEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 0; // No vanilla XP orbs; grants pure Persona EXP
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 400.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 12.0D)
                .add(Attributes.FOLLOW_RANGE, 36.0D)
                .add(Attributes.ARMOR, 8.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(BOSS_TYPE, BossType.PRIESTESS.id);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 18.0F));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public BossType getBossType() {
        return BossType.byId(this.entityData.get(BOSS_TYPE));
    }

    public void setBossType(BossType type) {
        this.entityData.set(BOSS_TYPE, type.id);
        if (this.getAttribute(Attributes.MAX_HEALTH) != null) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(type.hp);
            this.setHealth((float) type.hp);
        }
        if (this.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
            this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(type.atk);
        }
        this.bossEvent.setName(Component.literal("§b" + type.title));
        this.setCustomName(Component.literal("§b" + type.title));
        this.setCustomNameVisible(true);
    }

    public ElementType getWeakness() {
        return getBossType().weakness;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
            if (this.tickCount % 5 == 0 && this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY() + 1.8, this.getZ(), 6, 1.0, 1.2, 1.0, 0.02);
            }
            specialAttackTimer--;
            if (specialAttackTimer <= 0 && this.getTarget() != null) {
                specialAttackTimer = 90;
                performBossAoeAttack();
            }
        }
    }

    private void performBossAoeAttack() {
        if (!(this.level() instanceof ServerLevel sl)) return;
        BossType bt = getBossType();
        sl.playSound(null, this.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 1.2f, 0.8f);
        sl.sendParticles(ParticleTypes.SONIC_BOOM, this.getX(), this.getY() + 1.5, this.getZ(), 12, 3.0, 1.0, 3.0, 0.0);
        List<Player> players = sl.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(10.0));
        for (Player p : players) {
            p.hurt(this.damageSources().magic(), (float) (bt.atk * 0.85));
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("BossType", getBossType().id);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("BossType")) {
            setBossType(BossType.byId(tag.getString("BossType")));
        }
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
