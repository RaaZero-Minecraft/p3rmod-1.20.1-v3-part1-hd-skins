package com.p3rmod.entity;

import com.p3rmod.capability.PlayerPersonaProvider;
import com.p3rmod.core.PersonaSpecies;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import javax.annotation.Nullable;
import java.util.UUID;

public class PersonaEntity extends PathfinderMob implements GeoEntity {
    private static final EntityDataAccessor<String> SPECIES_ID =
            SynchedEntityData.defineId(PersonaEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> ATTACK_TICKS =
            SynchedEntityData.defineId(PersonaEntity.class, EntityDataSerializers.INT);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private UUID ownerUuid;

    public PersonaEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
        this.setInvulnerable(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 100.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.5D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(SPECIES_ID, "orpheus");
        this.entityData.define(ATTACK_TICKS, 0);
    }

    public void setOwner(Player player) {
        this.ownerUuid = player.getUUID();
    }

    @Nullable
    public Player getOwner() {
        if (this.ownerUuid == null) return null;
        return this.level().getPlayerByUUID(this.ownerUuid);
    }

    public String getSpeciesId() {
        return this.entityData.get(SPECIES_ID);
    }

    public void setSpecies(PersonaSpecies species) {
        this.entityData.set(SPECIES_ID, species.getId());
    }

    public void triggerAttackAnimation() {
        this.entityData.set(ATTACK_TICKS, 18);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            Player owner = getOwner();
            if (owner == null || !owner.isAlive()) {
                this.discard();
                return;
            }
            owner.getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(data -> {
                if (!data.isSummoned()) {
                    this.discard();
                } else {
                    String activeId = data.getActivePersona().getSpecies().getId();
                    if (!activeId.equals(getSpeciesId())) {
                        this.entityData.set(SPECIES_ID, activeId);
                    }
                }
            });

            int atk = this.entityData.get(ATTACK_TICKS);
            if (atk > 0) {
                this.entityData.set(ATTACK_TICKS, atk - 1);
            }

            // Hover behind and slightly above owner's right shoulder, or lunge forward when attacking
            Vec3 look = owner.getLookAngle();
            Vec3 horizontalForward = new Vec3(look.x, 0, look.z).normalize();
            if (horizontalForward.lengthSqr() < 0.001) {
                horizontalForward = new Vec3(0, 0, 1);
            }
            Vec3 right = new Vec3(-horizontalForward.z, 0, horizontalForward.x);
            double bob = Math.sin(this.tickCount * 0.12) * 0.18;

            Vec3 targetPos;
            if (atk > 0) {
                targetPos = owner.position().add(horizontalForward.scale(1.8)).add(0, 1.4 + bob, 0);
            } else {
                targetPos = owner.position()
                        .subtract(horizontalForward.scale(1.25))
                        .add(right.scale(0.65))
                        .add(0, 1.35 + bob, 0);
            }

            Vec3 nextPos = this.position().lerp(targetPos, 0.35);
            this.setPos(nextPos.x, nextPos.y, nextPos.z);
            this.setYRot(owner.getYRot());
            this.yBodyRot = owner.getYRot();
            this.yHeadRot = owner.getYRot();

            if (this.tickCount % 4 == 0 && this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY() + 0.5, this.getZ(), 1, 0.35, 0.4, 0.35, 0.01);
            }
        }
    }

    @Override
    public boolean isPushable() { return false; }

    @Override
    protected void doPush(Entity entity) {}

    @Override
    public boolean hurt(DamageSource source, float amount) { return false; }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("SpeciesId", getSpeciesId());
        if (ownerUuid != null) tag.putUUID("Owner", ownerUuid);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("SpeciesId")) this.entityData.set(SPECIES_ID, tag.getString("SpeciesId"));
        if (tag.hasUUID("Owner")) this.ownerUuid = tag.getUUID("Owner");
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 3, state -> {
            if (this.entityData.get(ATTACK_TICKS) > 0) {
                return state.setAndContinue(RawAnimation.begin().thenPlay("attack"));
            }
            return state.setAndContinue(RawAnimation.begin().thenLoop("idle"));
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
