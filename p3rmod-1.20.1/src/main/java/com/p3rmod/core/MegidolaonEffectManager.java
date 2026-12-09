package com.p3rmod.core;

import com.p3rmod.block.ModBlocks;
import com.p3rmod.world.TartarusManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Persona 3 Reload-faithful multi-stage Megidolaon VFX & Terrain Destruction sequencer:
 * - Tick 0:  Ground Arcane Magic Circle + Skyward Almighty Sphere Convergence
 * - Tick 7:  Colossal Descending Pillar of Light (Orbital Beam + Helical Spiral)
 * - Tick 11: Ground Zero Detonation, Hemispherical Terrain Crater & Shockwave Dome
 * - Tick 16: Expanding Almighty Shockwave Ring #2
 * - Tick 22: Lingering Cosmic Embers & Aftershock Ring #3
 */
public class MegidolaonEffectManager {

    private static final DustParticleOptions CYAN_ALMIGHTY =
            new DustParticleOptions(new Vector3f(0.18f, 0.95f, 1.0f), 2.4f);
    private static final DustParticleOptions GOLD_ALMIGHTY =
            new DustParticleOptions(new Vector3f(1.0f, 0.85f, 0.25f), 2.2f);
    private static final DustParticleOptions VIOLET_CORE =
            new DustParticleOptions(new Vector3f(0.75f, 0.35f, 1.0f), 2.6f);

    private static final List<ActiveMegidolaon> ACTIVE_CASTS = new ArrayList<>();

    private static class ActiveMegidolaon {
        final ServerLevel level;
        final ServerPlayer caster;
        final Vec3 center;
        int age = 0;

        ActiveMegidolaon(ServerLevel level, ServerPlayer caster, Vec3 center) {
            this.level = level;
            this.caster = caster;
            this.center = center;
        }
    }

    public static void trigger(ServerLevel level, ServerPlayer caster, Vec3 center) {
        ActiveMegidolaon cast = new ActiveMegidolaon(level, caster, center);
        ACTIVE_CASTS.add(cast);
        playStage0ChargeAndMagicCircle(cast);
    }

    public static void tick(ServerLevel level) {
        if (ACTIVE_CASTS.isEmpty()) return;
        Iterator<ActiveMegidolaon> it = ACTIVE_CASTS.iterator();
        while (it.hasNext()) {
            ActiveMegidolaon cast = it.next();
            if (cast.level != level) continue;
            cast.age++;

            if (cast.age == 4) {
                playStage0ChargeAndMagicCircle(cast);
            } else if (cast.age == 7) {
                playStage1DescendingOrbitalBeam(cast);
            } else if (cast.age == 11) {
                playStage2DetonationAndTerrainDestruction(cast);
            } else if (cast.age == 16) {
                playStage3AftershockRing(cast, 7.5, 0.45);
            } else if (cast.age == 22) {
                playStage3AftershockRing(cast, 10.5, 0.25);
                it.remove();
            } else if (cast.age > 24) {
                it.remove();
            }
        }
    }

    /**
     * Stage 0 (Tick 0 & 4): Ground Magic Circle + Skyward Almighty Sphere Convergence
     */
    private static void playStage0ChargeAndMagicCircle(ActiveMegidolaon cast) {
        ServerLevel level = cast.level;
        Vec3 c = cast.center;
        double skyY = c.y + 18.0;

        if (cast.age == 0) {
            level.playSound(null, BlockPos.containing(c), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 2.0f, 0.65f);
            level.playSound(null, BlockPos.containing(c), SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.PLAYERS, 1.8f, 0.75f);
        }

        // 1. Ground Arcane Magic Circle (Outer Ring + Inner Hexagram Star)
        double outerRadius = 6.2;
        int ringPoints = 48;
        for (int i = 0; i < ringPoints; i++) {
            double ang = (i / (double) ringPoints) * Math.PI * 2.0;
            double rx = c.x + Math.cos(ang) * outerRadius;
            double rz = c.z + Math.sin(ang) * outerRadius;
            level.sendParticles(CYAN_ALMIGHTY, rx, c.y + 0.2, rz, 1, 0, 0, 0, 0);
            if (i % 2 == 0) {
                level.sendParticles(ParticleTypes.END_ROD, rx, c.y + 0.25, rz, 1, 0, 0.02, 0, 0.01);
            }
        }

        // Inner rotating star lines
        for (int k = 0; k < 6; k++) {
            double a1 = (k / 6.0) * Math.PI * 2.0 + (cast.age * 0.15);
            double a2 = ((k + 2) / 6.0) * Math.PI * 2.0 + (cast.age * 0.15);
            Vec3 p1 = new Vec3(c.x + Math.cos(a1) * outerRadius, c.y + 0.22, c.z + Math.sin(a1) * outerRadius);
            Vec3 p2 = new Vec3(c.x + Math.cos(a2) * outerRadius, c.y + 0.22, c.z + Math.sin(a2) * outerRadius);
            for (int s = 0; s <= 10; s++) {
                Vec3 pt = p1.lerp(p2, s / 10.0);
                level.sendParticles(GOLD_ALMIGHTY, pt.x, pt.y, pt.z, 1, 0, 0, 0, 0);
            }
        }

        // 2. Skyward Almighty Core Sphere + Converging Light Rays
        level.sendParticles(ParticleTypes.FLASH, c.x, skyY, c.z, 2, 0.2, 0.2, 0.2, 0.0);
        level.sendParticles(VIOLET_CORE, c.x, skyY, c.z, 35, 1.4, 1.4, 1.4, 0.02);
        level.sendParticles(CYAN_ALMIGHTY, c.x, skyY, c.z, 35, 2.0, 2.0, 2.0, 0.03);
        level.sendParticles(ParticleTypes.END_ROD, c.x, skyY, c.z, 40, 2.5, 2.5, 2.5, 0.08);
    }

    /**
     * Stage 1 (Tick 7): Descending Orbital Pillar of Almighty Light
     */
    private static void playStage1DescendingOrbitalBeam(ActiveMegidolaon cast) {
        ServerLevel level = cast.level;
        Vec3 c = cast.center;

        level.playSound(null, BlockPos.containing(c), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 2.4f, 0.85f);
        level.playSound(null, BlockPos.containing(c), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 2.0f, 1.15f);

        // Vertical column of Sonic Boom rings + Triple Helix Energy Spiral from y+20 down to ground
        for (double h = 20.0; h >= 0.0; h -= 1.0) {
            double y = c.y + h;
            if ((int) h % 2 == 0) {
                level.sendParticles(ParticleTypes.SONIC_BOOM, c.x, y, c.z, 1, 0, 0, 0, 0);
            }
            level.sendParticles(ParticleTypes.END_ROD, c.x, y, c.z, 4, 0.45, 0.2, 0.45, 0.02);
            level.sendParticles(CYAN_ALMIGHTY, c.x, y, c.z, 4, 0.7, 0.2, 0.7, 0.02);

            for (int arm = 0; arm < 3; arm++) {
                double spiralAng = (h * 0.55) + (arm * (Math.PI * 2.0 / 3.0));
                double rad = 1.6 + (h * 0.05);
                double sx = c.x + Math.cos(spiralAng) * rad;
                double sz = c.z + Math.sin(spiralAng) * rad;
                level.sendParticles(arm == 0 ? GOLD_ALMIGHTY : VIOLET_CORE, sx, y, sz, 1, 0, 0, 0, 0);
            }
        }
    }

    /**
     * Stage 2 (Tick 11): Ground Zero Almighty Detonation + Terrain Destruction
     */
    private static void playStage2DetonationAndTerrainDestruction(ActiveMegidolaon cast) {
        ServerLevel level = cast.level;
        Vec3 c = cast.center;
        BlockPos centerPos = BlockPos.containing(c);

        // Thunderous multi-layered impact audio
        level.playSound(null, centerPos, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 2.6f, 0.65f);
        level.playSound(null, centerPos, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 2.5f, 0.55f);
        level.playSound(null, centerPos, SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 2.2f, 0.7f);

        // Blinding central flash & pillar explosion
        level.sendParticles(ParticleTypes.FLASH, c.x, c.y + 1.5, c.z, 6, 1.2, 1.2, 1.2, 0.0);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y + 1.2, c.z, 6, 2.2, 1.4, 2.2, 0.0);
        level.sendParticles(ParticleTypes.SONIC_BOOM, c.x, c.y + 1.2, c.z, 5, 1.5, 0.8, 1.5, 0.0);
        level.sendParticles(ParticleTypes.END_ROD, c.x, c.y + 2.0, c.z, 110, 3.8, 3.2, 3.8, 0.25);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, c.x, c.y + 1.5, c.z, 80, 3.5, 2.5, 3.5, 0.18);
        level.sendParticles(CYAN_ALMIGHTY, c.x, c.y + 1.5, c.z, 70, 3.6, 2.4, 3.6, 0.15);
        level.sendParticles(GOLD_ALMIGHTY, c.x, c.y + 1.5, c.z, 55, 3.2, 2.0, 3.2, 0.15);

        // Ground-level expanding shockwave ring #1
        playStage3AftershockRing(cast, 4.8, 0.75);

        // Perform controlled, dramatic Terrain Destruction
        destroyTerrainCrater(level, centerPos);
    }

    /**
     * Stage 3 (Tick 16 & 22): Expanding Almighty Shockwave Dome & Rings
     */
    private static void playStage3AftershockRing(ActiveMegidolaon cast, double radius, double intensity) {
        ServerLevel level = cast.level;
        Vec3 c = cast.center;
        int points = 56;
        for (int i = 0; i < points; i++) {
            double ang = (i / (double) points) * Math.PI * 2.0;
            double rx = c.x + Math.cos(ang) * radius;
            double rz = c.z + Math.sin(ang) * radius;
            level.sendParticles(CYAN_ALMIGHTY, rx, c.y + 0.4, rz, 1, 0.1, 0.2, 0.1, 0.02);
            level.sendParticles(ParticleTypes.END_ROD, rx, c.y + 0.8, rz, 1, 0.15, 0.4, 0.15, 0.04);
            if (i % 4 == 0) {
                level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, rx, c.y + 0.5, rz, 1, 0.2, 0.3, 0.2, 0.03);
            }
            if (intensity > 0.5 && i % 7 == 0) {
                level.sendParticles(ParticleTypes.SONIC_BOOM, rx, c.y + 1.0, rz, 1, 0, 0, 0, 0);
            }
        }
    }

    /**
     * Carves an authentic hemispherical crater in the world while safeguarding Tartarus floor/stairs/clock
     * and unbreakable blocks so players never fall into the void or soft-lock Tartarus progression.
     */
    private static void destroyTerrainCrater(ServerLevel level, BlockPos center) {
        boolean inTartarus = TartarusManager.isInTartarus(level);
        RandomSource rand = level.getRandom();
        int radius = 5;
        BlockPos.MutableBlockPos mpos = new BlockPos.MutableBlockPos();

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -4; dy <= 6; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    // Ellipsoidal crater metric (wider horizontally, clean bowl depth)
                    double normDist = (dx * dx) / 27.0 + (dy * dy) / 18.0 + (dz * dz) / 27.0;
                    if (normDist > 1.0 + (rand.nextDouble() * 0.14 - 0.07)) {
                        continue;
                    }

                    mpos.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);

                    // Inside Tartarus: preserve the floor platform (y <= 64) so players don't fall into the void,
                    // while obliterating arena pillars and upper/outer walls (y >= 65)!
                    if (inTartarus && mpos.getY() <= 64) {
                        continue;
                    }

                    BlockState state = level.getBlockState(mpos);
                    if (state.isAir() || state.getFluidState().isSource()) {
                        continue;
                    }

                    // Protect essential P3R progression blocks & bedrock
                    if (state.is(ModBlocks.VELVET_DOOR.get())
                            || state.is(ModBlocks.TARTARUS_STAIRS.get())
                            || state.is(ModBlocks.TARTARUS_CLOCK.get())
                            || state.is(Blocks.BEDROCK)
                            || state.getDestroySpeed(level, mpos) < 0.0f) {
                        continue;
                    }

                    // Spawn block shatter particles on outer shell for visual impact without lag
                    if (normDist > 0.72 && rand.nextFloat() < 0.35f) {
                        level.sendParticles(
                                new BlockParticleOption(ParticleTypes.BLOCK, state),
                                mpos.getX() + 0.5, mpos.getY() + 0.5, mpos.getZ() + 0.5,
                                4, 0.3, 0.3, 0.3, 0.12
                        );
                    }

                    // Drop a fraction of blocks (15%) so massive craters don't cause entity lag
                    if (rand.nextFloat() < 0.15f) {
                        Block.dropResources(state, level, mpos);
                    }
                    level.setBlock(mpos, Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
    }
}
