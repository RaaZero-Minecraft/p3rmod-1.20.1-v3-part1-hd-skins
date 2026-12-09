package com.p3rmod.core;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

public enum ElementType {
    SLASH("斬撃", 0xD9D9D9, ParticleTypes.SWEEP_ATTACK, SoundEvents.PLAYER_ATTACK_SWEEP),
    STRIKE("打撃", 0xE6B800, ParticleTypes.CRIT, SoundEvents.PLAYER_ATTACK_STRONG),
    PIERCE("貫通", 0x99CCFF, ParticleTypes.ENCHANTED_HIT, SoundEvents.TRIDENT_HIT),
    FIRE("火炎", 0xFF5522, ParticleTypes.FLAME, SoundEvents.FIRECHARGE_USE),
    ICE("氷結", 0x44DDFF, ParticleTypes.SNOWFLAKE, SoundEvents.GLASS_BREAK),
    ELEC("電撃", 0xFFEE33, ParticleTypes.ELECTRIC_SPARK, SoundEvents.LIGHTNING_BOLT_THUNDER),
    WIND("疾風", 0x44FF88, ParticleTypes.CLOUD, SoundEvents.ELYTRA_FLYING),
    LIGHT("祝福", 0xFFF2AA, ParticleTypes.END_ROD, SoundEvents.BEACON_ACTIVATE),
    DARK("呪怨", 0xAA33FF, ParticleTypes.SOUL_FIRE_FLAME, SoundEvents.WITHER_SHOOT),
    ALMIGHTY("万能", 0x33FFFF, ParticleTypes.SONIC_BOOM, SoundEvents.WARDEN_SONIC_BOOM),
    HEAL("回復", 0x66FF99, ParticleTypes.HEART, SoundEvents.AMETHYST_BLOCK_CHIME);

    private final String japaneseName;
    private final int color;
    private final ParticleOptions particle;
    private final SoundEvent sound;

    ElementType(String japaneseName, int color, ParticleOptions particle, SoundEvent sound) {
        this.japaneseName = japaneseName;
        this.color = color;
        this.particle = particle;
        this.sound = sound;
    }

    public String getJapaneseName() {
        return japaneseName;
    }

    public int getColor() {
        return color;
    }

    public ParticleOptions getParticle() {
        return particle;
    }

    public SoundEvent getSound() {
        return sound;
    }
}
