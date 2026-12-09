package com.p3rmod.core;

import com.p3rmod.entity.BossShadowEntity;
import com.p3rmod.entity.GoldenHandEntity;
import com.p3rmod.entity.ShadowEntity;
import com.p3rmod.entity.ChidoriEntity;
import com.p3rmod.entity.JinEntity;
import com.p3rmod.entity.TakayaEntity;
import com.p3rmod.network.DamagePopupS2CPacket;
import com.p3rmod.network.ModNetwork;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;

public enum PersonaSkill {
    // Fire (アギ系)
    AGI("agi", "アギ", ElementType.FIRE, 9.5f, 4, false, false, false),
    AGILAO("agilao", "アギラオ", ElementType.FIRE, 16.5f, 8, false, false, false),
    AGIDYNE("agidyne", "アギダイン", ElementType.FIRE, 27.0f, 14, false, false, false),
    MARAGIDYNE("maragidyne", "マハラギダイン", ElementType.FIRE, 25.0f, 24, false, true, false),

    // Ice (ブフ系)
    BUFU("bufu", "ブフ", ElementType.ICE, 9.5f, 4, false, false, false),
    BUFULA("bufula", "ブフーラ", ElementType.ICE, 16.5f, 8, false, false, false),
    BUFUDYNE("bufudyne", "ブフダイン", ElementType.ICE, 27.0f, 14, false, false, false),
    MABUFUDYNE("mabufudyne", "マハブフダイン", ElementType.ICE, 25.0f, 24, false, true, false),

    // Elec (ジオ系 - 雷エフェクト)
    ZIO("zio", "ジオ", ElementType.ELEC, 9.5f, 4, false, false, false),
    ZIONGA("zionga", "ジオンガ", ElementType.ELEC, 16.5f, 8, false, false, false),
    ZIODYNE("ziodyne", "ジオダイン", ElementType.ELEC, 27.0f, 14, false, false, false),
    MAZIODYNE("maziodyne", "マハジオダイン", ElementType.ELEC, 25.0f, 24, false, true, false),

    // Wind (ガル系 - 風エフェクト)
    GARU("garu", "ガル", ElementType.WIND, 9.5f, 4, false, false, false),
    GARULA("garula", "ガルーラ", ElementType.WIND, 16.5f, 8, false, false, false),
    GARUDYNE("garudyne", "ガルダイン", ElementType.WIND, 27.0f, 14, false, false, false),
    MAGARUDYNE("magarudyne", "マハガルダイン", ElementType.WIND, 25.0f, 24, false, true, false),

    // Light (コウガ・ハマ系 - 光エフェクト)
    KOUHA("kouha", "コウハ", ElementType.LIGHT, 11.5f, 6, false, false, false),
    KOUGAON("kougaon", "コウガオン", ElementType.LIGHT, 28.5f, 16, false, true, false),
    HAMA("hama", "ハマ", ElementType.LIGHT, 14.0f, 8, false, false, false),
    HAMAON("hamaon", "ハマオン", ElementType.LIGHT, 26.0f, 15, false, false, false),
    MAHAMAON("mahamaon", "マハンマオン", ElementType.LIGHT, 25.0f, 26, false, true, false),

    // Dark (エイハ・ムド系 - 闇エフェクト)
    EIHA("eiha", "エイハ", ElementType.DARK, 11.5f, 6, false, false, false),
    EIGAON("eigaon", "エイガオン", ElementType.DARK, 28.5f, 16, false, true, false),
    MUDO("mudo", "ムド", ElementType.DARK, 14.0f, 8, false, false, false),
    MUDOON("mudoon", "ムドオン", ElementType.DARK, 26.0f, 15, false, false, false),
    MAMUDOON("mamudoon", "マハムドオン", ElementType.DARK, 25.0f, 26, false, true, false),

    // Almighty (万能)
    MEGIDOLAON("megidolaon", "メギドラオン", ElementType.ALMIGHTY, 39.0f, 35, false, true, false),

    // Physical (Cost is % of Max HP)
    BASH("bash", "突撃", ElementType.STRIKE, 11.5f, 6, true, false, false),
    VORPAL_BLADE("vorpal_blade", "空間殺法", ElementType.SLASH, 29.5f, 14, true, true, false),
    GODS_HAND("gods_hand", "ゴッドハンド", ElementType.STRIKE, 37.0f, 16, true, false, false),

    // Healing
    DIA("dia", "ディア", ElementType.HEAL, 8.5f, 4, false, false, false),
    DIARAHAN("diarahan", "ディアラハン", ElementType.HEAL, 40.0f, 18, false, false, false),

    // Theurgy (Ultimate - requires 100% Theurgy Gauge)
    CADENZA("cadenza", "カデンツァ", ElementType.HEAL, 20.0f, 0, false, true, true),
    ARMAGEDDON("armageddon", "ハルマゲドン", ElementType.ALMIGHTY, 125.0f, 0, false, true, true);

    private final String id;
    private final String japaneseName;
    private final ElementType element;
    private final float basePower;
    private final int cost;
    private final boolean physical;
    private final boolean aoe;
    private final boolean theurgy;

    PersonaSkill(String id, String japaneseName, ElementType element, float basePower, int cost,
                 boolean physical, boolean aoe, boolean theurgy) {
        this.id = id;
        this.japaneseName = japaneseName;
        this.element = element;
        this.basePower = basePower;
        this.cost = cost;
        this.physical = physical;
        this.aoe = aoe;
        this.theurgy = theurgy;
    }

    public String getId() { return id; }
    public String getJapaneseName() { return japaneseName; }
    public ElementType getElement() { return element; }
    public float getBasePower() { return basePower; }
    public int getCost() { return cost; }
    public boolean isPhysical() { return physical; }
    public boolean isAoe() { return aoe; }
    public boolean isTheurgy() { return theurgy; }

    public static PersonaSkill byId(String id) {
        for (PersonaSkill s : values()) {
            if (s.id.equalsIgnoreCase(id)) return s;
        }
        return AGI;
    }

    /**
     * Executes the skill with full Minecraft elemental particle/entity effects
     * and returns true if a Weakness (1MORE) was triggered.
     */
    public boolean execute(ServerLevel level, ServerPlayer player, PersonaInstance persona, @Nullable LivingEntity primaryTarget) {
        level.playSound(null, player.blockPosition(), element.getSound(), SoundSource.PLAYERS, 1.0f, 1.0f);

        if (element == ElementType.HEAL) {
            float healAmount = basePower + (persona.getMag() * 0.25f);
            player.heal(healAmount);
            if (theurgy) {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 400, 1));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 400, 1));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 400, 1));
            }
            level.sendParticles(ParticleTypes.HEART, player.getX(), player.getY() + 1.2, player.getZ(), 20, 0.7, 0.8, 0.7, 0.05);
            level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0, player.getZ(), 25, 0.8, 1.0, 0.8, 0.06);
            return false;
        }

        double range = theurgy ? 20.0 : (aoe ? 12.0 : 15.0);
        Vec3 look = player.getLookAngle();
        Vec3 center = primaryTarget != null ? primaryTarget.position() : player.position().add(look.scale(aoe ? 5.0 : 7.5));

        List<LivingEntity> targets;
        if (aoe || theurgy) {
            AABB box = player.getBoundingBox().inflate(range);
            targets = level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive());
        } else if (primaryTarget != null && primaryTarget.isAlive()) {
            targets = List.of(primaryTarget);
        } else {
            AABB box = new AABB(center.subtract(2.8, 2.8, 2.8), center.add(2.8, 2.8, 2.8));
            targets = level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive());
        }

        // Spawn elemental effect at cast center even if no target is hit
        if (this == MEGIDOLAON) {
            MegidolaonEffectManager.trigger(level, player, center);
        } else {
            spawnElementalVisuals(level, player, center, aoe || theurgy);
        }

        int statScaling = physical ? persona.getStr() : persona.getMag();
        float totalPower = basePower * (1.0f + (statScaling * 0.025f)) * (1.0f + (persona.getLevel() * 0.015f));

        boolean triggeredOneMore = false;
        for (LivingEntity target : targets) {
            float multiplier = 1.0f;
            boolean isWeak = false;

            if (target instanceof ShadowEntity shadow) {
                if (shadow.getWeakness() == element) {
                    multiplier = 1.65f;
                    isWeak = true;
                } else if (shadow.getResistance() == element) {
                    multiplier = 0.5f;
                }
            } else if (target instanceof BossShadowEntity boss) {
                if (boss.getWeakness() == element) {
                    multiplier = 1.4f;
                    isWeak = true;
                }
            } else if (target instanceof TakayaEntity takaya) {
                if (takaya.getWeakness() == element) {
                    multiplier = 1.35f;
                    isWeak = true;
                }
            } else if (target instanceof JinEntity jin) {
                if (jin.getWeakness() == element) {
                    multiplier = 1.35f;
                    isWeak = true;
                }
            } else if (target instanceof ChidoriEntity chidori) {
                if (chidori.getWeakness() == element) {
                    multiplier = 1.35f;
                    isWeak = true;
                }
            } else if (target instanceof GoldenHandEntity) {
                // Golden Hand resists magic slightly but takes heavy damage from Physical / Almighty
                if (physical || element == ElementType.ALMIGHTY) {
                    multiplier = 1.5f;
                    isWeak = true;
                } else {
                    multiplier = 0.65f;
                }
            }

            float finalDamage = totalPower * multiplier;
            target.hurt(level.damageSources().playerAttack(player), finalDamage);
            applyElementalEffectsAndParticles(level, player, target);

            if (isWeak) {
                triggeredOneMore = true;
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 5));
                ModNetwork.sendToPlayer(new DamagePopupS2CPacket(target.getId(), finalDamage, true), player);
            } else {
                ModNetwork.sendToPlayer(new DamagePopupS2CPacket(target.getId(), finalDamage, false), player);
            }
        }
        return triggeredOneMore;
    }

    private void spawnElementalVisuals(ServerLevel level, ServerPlayer player, Vec3 pos, boolean wide) {
        double spread = wide ? 3.5 : 1.0;
        int count = wide ? 65 : 28;
        switch (element) {
            case FIRE -> {
                level.sendParticles(ParticleTypes.FLAME, pos.x, pos.y + 0.8, pos.z, count, spread, 1.0, spread, 0.08);
                level.sendParticles(ParticleTypes.LAVA, pos.x, pos.y + 0.6, pos.z, count / 3, spread * 0.8, 0.6, spread * 0.8, 0.05);
                level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.x, pos.y + 1.2, pos.z, count / 3, spread, 1.0, spread, 0.03);
            }
            case ICE -> {
                level.sendParticles(ParticleTypes.SNOWFLAKE, pos.x, pos.y + 1.0, pos.z, count + 20, spread, 1.2, spread, 0.06);
                level.sendParticles(ParticleTypes.ITEM_SNOWBALL, pos.x, pos.y + 0.9, pos.z, count / 2, spread, 0.9, spread, 0.08);
            }
            case WIND -> {
                level.sendParticles(ParticleTypes.CLOUD, pos.x, pos.y + 0.9, pos.z, count + 15, spread, 1.1, spread, 0.14);
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, pos.x, pos.y + 1.1, pos.z, wide ? 12 : 4, spread * 0.7, 0.8, spread * 0.7, 0.0);
            }
            case DARK -> {
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, pos.x, pos.y + 0.9, pos.z, count, spread, 1.1, spread, 0.07);
                level.sendParticles(ParticleTypes.SQUID_INK, pos.x, pos.y + 1.0, pos.z, count / 2, spread, 1.0, spread, 0.08);
                level.sendParticles(ParticleTypes.SCULK_SOUL, pos.x, pos.y + 1.1, pos.z, count / 3, spread * 0.8, 0.8, spread * 0.8, 0.05);
            }
            case LIGHT -> {
                level.sendParticles(ParticleTypes.END_ROD, pos.x, pos.y + 1.2, pos.z, count + 15, spread, 1.5, spread, 0.09);
                level.sendParticles(ParticleTypes.FLASH, pos.x, pos.y + 1.2, pos.z, wide ? 4 : 1, 0.3, 0.3, 0.3, 0.0);
                level.sendParticles(ParticleTypes.GLOW, pos.x, pos.y + 1.0, pos.z, count / 2, spread, 1.2, spread, 0.05);
            }
            case ELEC -> {
                // Visual-only Minecraft Lightning Bolt (authentic thunder & lightning without fire/item destruction)
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
                if (bolt != null) {
                    bolt.moveTo(pos.x, pos.y, pos.z);
                    bolt.setVisualOnly(true);
                    level.addFreshEntity(bolt);
                }
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.x, pos.y + 1.0, pos.z, count + 20, spread, 1.2, spread, 0.18);
            }
            default -> level.sendParticles(element.getParticle(), pos.x, pos.y + 1.0, pos.z, count, spread, 1.0, spread, 0.08);
        }
    }

    private void applyElementalEffectsAndParticles(ServerLevel level, ServerPlayer player, LivingEntity target) {
        double x = target.getX();
        double y = target.getY() + target.getBbHeight() * 0.5;
        double z = target.getZ();

        switch (element) {
            case FIRE -> {
                target.setSecondsOnFire(6);
                level.sendParticles(ParticleTypes.FLAME, x, y, z, 28, 0.5, 0.6, 0.5, 0.07);
                level.sendParticles(ParticleTypes.LAVA, x, y, z, 8, 0.4, 0.4, 0.4, 0.04);
                level.playSound(null, target.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.9f, 1.1f);
            }
            case ICE -> {
                // Triggers Minecraft's genuine freezing state (frost overlay & freeze damage) + Slowness
                target.setTicksFrozen(Math.max(target.getTicksFrozen(), 280));
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 3));
                level.sendParticles(ParticleTypes.SNOWFLAKE, x, y, z, 32, 0.6, 0.7, 0.6, 0.06);
                level.sendParticles(ParticleTypes.ITEM_SNOWBALL, x, y, z, 14, 0.5, 0.5, 0.5, 0.08);
                level.playSound(null, target.blockPosition(), SoundEvents.PLAYER_HURT_FREEZE, SoundSource.PLAYERS, 1.0f, 1.0f);
            }
            case WIND -> {
                Vec3 away = target.position().subtract(player.position()).normalize();
                target.push(away.x * 0.85, 0.65, away.z * 0.85);
                target.hurtMarked = true;
                level.sendParticles(ParticleTypes.CLOUD, x, y, z, 26, 0.6, 0.7, 0.6, 0.14);
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, x, y + 0.3, z, 3, 0.4, 0.3, 0.4, 0.0);
                level.playSound(null, target.blockPosition(), SoundEvents.PHANTOM_FLAP, SoundSource.PLAYERS, 1.1f, 1.3f);
            }
            case DARK -> {
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 90, 1));
                target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0));
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 24, 0.5, 0.6, 0.5, 0.06);
                level.sendParticles(ParticleTypes.SQUID_INK, x, y, z, 16, 0.5, 0.5, 0.5, 0.08);
                level.sendParticles(ParticleTypes.SCULK_SOUL, x, y, z, 10, 0.4, 0.5, 0.4, 0.05);
                level.playSound(null, target.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 1.1f, 0.8f);
            }
            case LIGHT -> {
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 160, 0));
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 80, 0));
                level.sendParticles(ParticleTypes.END_ROD, x, y, z, 28, 0.5, 0.8, 0.5, 0.08);
                level.sendParticles(ParticleTypes.FLASH, x, y + 0.4, z, 1, 0.1, 0.1, 0.1, 0.0);
                level.playSound(null, target.blockPosition(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.PLAYERS, 1.1f, 1.4f);
            }
            case ELEC -> {
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
                if (bolt != null) {
                    bolt.moveTo(target.getX(), target.getY(), target.getZ());
                    bolt.setVisualOnly(true);
                    level.addFreshEntity(bolt);
                }
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1));
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, x, y, z, 32, 0.6, 0.7, 0.6, 0.18);
            }
            default -> level.sendParticles(element.getParticle(), x, y, z, 20, 0.5, 0.5, 0.5, 0.06);
        }
    }
}
