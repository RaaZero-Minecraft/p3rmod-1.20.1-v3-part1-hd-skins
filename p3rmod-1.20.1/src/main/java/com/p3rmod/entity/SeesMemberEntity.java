package com.p3rmod.entity;

import com.p3rmod.core.ElementType;
import com.p3rmod.core.PersonaSpecies;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * Neutral S.E.E.S. Member Entity.
 * Never attacks players unless provoked; fights Shadows & Strega alongside players.
 */
public class SeesMemberEntity extends PathfinderMob implements NeutralMob, GeoEntity {
    public enum MemberRole {
        YUKARI("yukari", "岳羽ゆかり (イオ使い)", PersonaSpecies.IO, ElementType.WIND, 180.0, 10.0),
        JUNPEI("junpei", "伊織順平 (ヘルメス使い)", PersonaSpecies.HERMES, ElementType.FIRE, 210.0, 13.0),
        AKIHIKO("akihiko", "真田明彦 (ポリデュークス使い)", PersonaSpecies.POLYDEUCES, ElementType.ELEC, 220.0, 14.0),
        MITSURU("mitsuru", "桐条美鶴 (ペンテシレア使い)", PersonaSpecies.PENTHESILEA, ElementType.ICE, 210.0, 13.5),
        FUUKA("fuuka", "山岸風花 (ルキア使い)", PersonaSpecies.LUCIA, ElementType.LIGHT, 170.0, 8.0),
        AIGIS("aigis", "アイギス (パラディオン使い)", PersonaSpecies.PALLADION, ElementType.PIERCE, 260.0, 15.5),
        KOROMARU("koromaru", "コロマル (ケルベロス使い)", PersonaSpecies.CERBERUS, ElementType.DARK, 195.0, 13.0),
        KEN("ken", "天田乾 (ネメシス使い)", PersonaSpecies.NEMESIS, ElementType.LIGHT, 185.0, 11.5),
        SHINJIRO("shinjiro", "荒垣真次郎 (カストール使い)", PersonaSpecies.CASTOR, ElementType.STRIKE, 270.0, 17.0);

        public final String id;
        public final String displayName;
        public final PersonaSpecies persona;
        public final ElementType signatureElement;
        public final double maxHp;
        public final double attackDamage;

        MemberRole(String id, String displayName, PersonaSpecies persona, ElementType signatureElement, double maxHp, double attackDamage) {
            this.id = id;
            this.displayName = displayName;
            this.persona = persona;
            this.signatureElement = signatureElement;
            this.maxHp = maxHp;
            this.attackDamage = attackDamage;
        }
    }

    private static final UniformInt PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(20, 39);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final MemberRole role;
    private int remainingPersistentAngerTime;
    @Nullable
    private UUID persistentAngerTarget;
    private int skillCooldown = 50;

    public SeesMemberEntity(EntityType<? extends PathfinderMob> type, Level level, MemberRole role) {
        super(type, level);
        this.role = role;
        this.setCustomName(Component.literal("§b[S.E.E.S.] §f" + role.displayName));
        this.setCustomNameVisible(true);
        if (this.getAttribute(Attributes.MAX_HEALTH) != null) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(role.maxHp);
            this.setHealth((float) role.maxHp);
        }
        if (this.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
            this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(role.attackDamage);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 200.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.31D)
                .add(Attributes.ATTACK_DAMAGE, 12.0D)
                .add(Attributes.FOLLOW_RANGE, 28.0D)
                .add(Attributes.ARMOR, 6.0D);
    }

    public MemberRole getRole() {
        return role;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15D, true));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.85D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        // Neutral: Only targets players if attacked first; proactively fights Shadows, Strega, and hostile monsters!
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::isAngryAt));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Mob.class, 5, false, false,
                mob -> mob instanceof Enemy && !(mob instanceof SeesMemberEntity)));
        this.targetSelector.addGoal(4, new ResetUniversalAngerTargetGoal<>(this, false));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide) {
            this.updatePersistentAnger((ServerLevel) this.level(), true);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.isAlive() && this.level() instanceof ServerLevel sl) {
            // Fuuka & Yukari periodically heal nearby non-angry players & S.E.E.S. allies
            if ((role == MemberRole.FUUKA || role == MemberRole.YUKARI) && this.tickCount % 100 == 0) {
                for (Player p : sl.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(10.0))) {
                    if (!this.isAngryAt(p) && p.getHealth() < p.getMaxHealth()) {
                        p.heal(4.0f);
                        sl.sendParticles(ParticleTypes.HEART, p.getX(), p.getY() + 1.5, p.getZ(), 4, 0.4, 0.4, 0.4, 0.02);
                    }
                }
            }

            LivingEntity target = this.getTarget();
            if (target != null && target.isAlive()) {
                skillCooldown--;
                if (skillCooldown <= 0 && this.distanceTo(target) < 16.0) {
                    skillCooldown = 55;
                    ElementType el = role.signatureElement;
                    sl.playSound(null, this.blockPosition(), el.getSound(), SoundSource.NEUTRAL, 0.85f, 1.1f);
                    sl.sendParticles(el.getParticle(), target.getX(), target.getY() + 1.0, target.getZ(), 20, 0.5, 0.6, 0.5, 0.06);
                    target.hurt(this.damageSources().mobAttack(this), (float) role.attackDamage);
                }
            }
        }
    }

    @Override
    public int getRemainingPersistentAngerTime() {
        return this.remainingPersistentAngerTime;
    }

    @Override
    public void setRemainingPersistentAngerTime(int time) {
        this.remainingPersistentAngerTime = time;
    }

    @Nullable
    @Override
    public UUID getPersistentAngerTarget() {
        return this.persistentAngerTarget;
    }

    @Override
    public void setPersistentAngerTarget(@Nullable UUID target) {
        this.persistentAngerTarget = target;
    }

    @Override
    public void startPersistentAngerTimer() {
        this.setRemainingPersistentAngerTime(PERSISTENT_ANGER_TIME.sample(this.random));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 4, state ->
                state.setAndContinue(RawAnimation.begin().thenLoop(state.isMoving() ? "walk" : "idle"))));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
