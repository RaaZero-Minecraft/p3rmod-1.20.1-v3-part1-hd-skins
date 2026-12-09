package com.p3rmod.world;

import com.p3rmod.P3RMod;
import com.p3rmod.block.ModBlocks;
import com.p3rmod.capability.PlayerPersonaProvider;
import com.p3rmod.entity.*;
import com.p3rmod.item.ModItems;
import com.p3rmod.network.ModNetwork;
import com.p3rmod.network.SyncPersonaDataS2CPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

/**
 * Ultra-Lightweight 100-Floor Tartarus Engine with Strict Shadow-Only Isolation.
 */
public class TartarusManager {
    public static final ResourceKey<Level> TARTARUS_KEY =
            ResourceKey.create(Registries.DIMENSION, new ResourceLocation(P3RMod.MODID, "tartarus"));

    private static final int ARENA_Y = 64;

    public static boolean isInTartarus(Level level) {
        return level != null && level.dimension().equals(TARTARUS_KEY);
    }

    /**
     * Strict whitelist for Tartarus: ONLY Players, Shadow-family mobs, summoned Personas,
     * and essential combat/drop entities are permitted. Every vanilla or external-mod mob is blocked.
     */
    public static boolean isShadowMob(Entity entity) {
        return (entity instanceof ShadowEntity)
                || (entity instanceof GoldenHandEntity)
                || (entity instanceof BossShadowEntity);
    }

    public static boolean isAllowedInTartarus(Entity entity) {
        return (entity instanceof Player)
                || isShadowMob(entity)
                || (entity instanceof PersonaEntity)
                || (entity instanceof ItemEntity)
                || (entity instanceof ExperienceOrb)
                || (entity instanceof LightningBolt)
                || (entity instanceof Projectile);
    }

    /**
     * Sweeps the entire Tartarus dimension and discards any foreign entity (including mobs
     * injected by external mods that bypass spawn events).
     */
    public static void purgeForeignEntities(ServerLevel tartarus) {
        if (!isInTartarus(tartarus)) return;
        List<Entity> toDiscard = new ArrayList<>();
        for (Entity e : tartarus.getAllEntities()) {
            if (!isAllowedInTartarus(e)) {
                toDiscard.add(e);
            }
        }
        for (Entity e : toDiscard) {
            e.discard();
        }
    }

    public static int getArenaCenterX(ServerPlayer player) {
        return Math.floorMod(player.getUUID().hashCode(), 32) * 256;
    }

    public static void enterTartarus(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) return;
        ServerLevel tartarus = server.getLevel(TARTARUS_KEY);
        if (tartarus == null) {
            player.sendSystemMessage(Component.literal("§cタルタロスディメンションの読み込みに失敗しました。"));
            return;
        }

        player.getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(data -> {
            if (!isInTartarus(player.level())) {
                data.setReturnLocation(
                        player.level().dimension().location().toString(),
                        player.getX(), player.getY(), player.getZ()
                );
            }
            int startFloor = Math.max(1, Math.min(100, data.getSavedTartarusFloor()));
            data.setCurrentTartarusFloor(startFloor);

            if (!hasReturnKey(player)) {
                ItemStack key = new ItemStack(ModItems.TARTARUS_KEY.get());
                if (!player.getInventory().add(key)) {
                    player.drop(key, false);
                }
                player.sendSystemMessage(Component.literal("§b[タルタロス突入] §e「タルタロスの帰還鍵」§fを手に入れました！使用すると元の世界へ帰還できます。"));
            }

            int cx = getArenaCenterX(player);
            buildFloorArena(tartarus, player, cx, startFloor);
            player.teleportTo(tartarus, cx + 0.5, ARENA_Y + 1.1, 8.5, 180.0f, 0.0f);

            tartarus.playSound(null, player.blockPosition(), SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.7f, 1.2f);
            ModNetwork.sendToPlayer(new SyncPersonaDataS2CPacket(data.saveNBT()), player);
        });
    }

    public static void goToFloor(ServerPlayer player, int targetFloor) {
        if (!(player.level() instanceof ServerLevel tartarus) || !isInTartarus(tartarus)) return;
        int floor = Math.max(1, Math.min(100, targetFloor));

        player.getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(data -> {
            data.setCurrentTartarusFloor(floor);
            int cx = getArenaCenterX(player);
            buildFloorArena(tartarus, player, cx, floor);
            player.teleportTo(tartarus, cx + 0.5, ARENA_Y + 1.1, 8.5, 180.0f, 0.0f);
            tartarus.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.8f, 1.3f);
            ModNetwork.sendToPlayer(new SyncPersonaDataS2CPacket(data.saveNBT()), player);
        });
    }

    public static void exitTartarus(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) return;

        if (player.level() instanceof ServerLevel tartarus && isInTartarus(tartarus)) {
            clearArenaEntities(tartarus, getArenaCenterX(player));
        }

        player.getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(data -> {
            ResourceLocation dimLoc = new ResourceLocation(data.getReturnDimension());
            ResourceKey<Level> destKey = ResourceKey.create(Registries.DIMENSION, dimLoc);
            ServerLevel destLevel = server.getLevel(destKey);
            if (destLevel == null) {
                destLevel = server.overworld();
            }
            player.teleportTo(destLevel, data.getReturnX(), data.getReturnY(), data.getReturnZ(), player.getYRot(), player.getXRot());
            destLevel.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 1.1f);
            player.displayClientMessage(Component.literal("§b[タルタロス帰還] §f現実世界へ戻りました。"), true);
            ModNetwork.sendToPlayer(new SyncPersonaDataS2CPacket(data.saveNBT()), player);
        });
    }

    public static boolean hasReturnKey(Player player) {
        if (player.getOffhandItem().is(ModItems.TARTARUS_KEY.get())) return true;
        for (ItemStack s : player.getInventory().items) {
            if (!s.isEmpty() && s.is(ModItems.TARTARUS_KEY.get())) return true;
        }
        return false;
    }

    private static void clearArenaEntities(ServerLevel level, int cx) {
        AABB arenaBox = new AABB(cx - 24, ARENA_Y - 5, -24, cx + 24, ARENA_Y + 35, 24);
        List<Entity> oldEntities = level.getEntitiesOfClass(Entity.class, arenaBox,
                e -> !(e instanceof Player) && !(e instanceof PersonaEntity));
        for (Entity e : oldEntities) {
            e.discard();
        }
    }

    private static void buildFloorArena(ServerLevel level, ServerPlayer player, int cx, int floor) {
        clearArenaEntities(level, cx);

        boolean isRooftop = (floor == 100);
        int radius = isRooftop ? 13 : 11;
        int wallHeight = isRooftop ? 3 : 8;

        BlockState floorMain = isRooftop ? Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState()
                : Blocks.DEEPSLATE_TILES.defaultBlockState();
        BlockState floorTrim = isRooftop ? Blocks.GOLD_BLOCK.defaultBlockState()
                : Blocks.SEA_LANTERN.defaultBlockState();
        BlockState wallMain = isRooftop ? Blocks.POLISHED_BLACKSTONE_WALL.defaultBlockState()
                : Blocks.CHISELED_DEEPSLATE.defaultBlockState();
        BlockState pillarBlock = Blocks.POLISHED_BASALT.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        BlockPos.MutableBlockPos mpos = new BlockPos.MutableBlockPos();

        for (int dx = -14; dx <= 14; dx++) {
            for (int dz = -14; dz <= 14; dz++) {
                boolean inside = Math.abs(dx) <= radius && Math.abs(dz) <= radius;
                boolean border = Math.abs(dx) == radius || Math.abs(dz) == radius;

                for (int dy = 0; dy <= 10; dy++) {
                    mpos.set(cx + dx, ARENA_Y + dy, dz);
                    if (!inside) {
                        if (!level.getBlockState(mpos).isAir()) {
                            level.setBlock(mpos, air, 2);
                        }
                        continue;
                    }

                    if (dy == 0) {
                        boolean isGrid = (dx % 4 == 0 && dz % 4 == 0);
                        level.setBlock(mpos, isGrid ? floorTrim : floorMain, 2);
                    } else if (dy == 8 && !isRooftop) {
                        boolean lightSpot = (dx == 0 && dz == 0) || (Math.abs(dx) == 6 && Math.abs(dz) == 6);
                        level.setBlock(mpos, lightSpot ? floorTrim : floorMain, 2);
                    } else if (border && dy <= wallHeight) {
                        level.setBlock(mpos, wallMain, 2);
                    } else {
                        level.setBlock(mpos, air, 2);
                    }
                }
            }
        }

        int pOff = radius - 3;
        for (int sx : new int[]{-pOff, pOff}) {
            for (int sz : new int[]{-pOff, pOff}) {
                int pHeight = isRooftop ? 6 : 7;
                for (int dy = 1; dy <= pHeight; dy++) {
                    level.setBlock(new BlockPos(cx + sx, ARENA_Y + dy, sz),
                            dy == pHeight ? floorTrim : pillarBlock, 2);
                }
            }
        }

        if (isRooftop) {
            BossShadowEntity nyx = ModEntities.BOSS_SHADOW.get().create(level);
            if (nyx != null) {
                nyx.setPos(cx + 0.5, ARENA_Y + 1.0, -5.5);
                nyx.setBossType(BossShadowEntity.BossType.NYX_AVATAR);
                nyx.setPersistenceRequired();
                level.addFreshEntity(nyx);
            }
            player.sendSystemMessage(Component.literal("§6§l【タルタロス最上層 100F：屋上】 §cニュクス・アバターが出現した！！"));
            level.sendParticles(ParticleTypes.END_ROD, cx + 0.5, ARENA_Y + 4.0, -5.5, 60, 3.0, 3.0, 3.0, 0.08);
            return;
        }

        BlockPos stairPos = new BlockPos(cx, ARENA_Y + 1, -radius + 2);
        level.setBlock(stairPos, ModBlocks.TARTARUS_STAIRS.get().defaultBlockState(), 2);
        level.setBlock(stairPos.below(), floorTrim, 2);

        if (floor % 10 == 0) {
            BlockPos clockPos = new BlockPos(cx - 4, ARENA_Y + 1, 5);
            level.setBlock(clockPos, ModBlocks.TARTARUS_CLOCK.get().defaultBlockState(), 2);
            level.setBlock(clockPos.below(), Blocks.GOLD_BLOCK.defaultBlockState(), 2);
            player.sendSystemMessage(Component.literal("§b§l[タルタロス 第" + floor + "層] §e中間セーブ時計が設置されています！右クリックで階層を記録できます。"));
        } else {
            player.displayClientMessage(Component.literal("§b[タルタロス 第" + floor + "層] §7北の階段から次の階層へ進めます"), true);
        }

        spawnFloorEnemies(level, cx, floor);
    }

    private static void spawnFloorEnemies(ServerLevel level, int cx, int floor) {
        RandomSource rand = level.getRandom();
        int baseTier = Math.max(1, Math.min(13, 1 + (floor / 8)));

        if (floor % 10 == 0) {
            BossShadowEntity guardian = ModEntities.BOSS_SHADOW.get().create(level);
            if (guardian != null) {
                guardian.setPos(cx + 0.5, ARENA_Y + 1.0, -3.5);
                BossShadowEntity.BossType type = switch ((floor / 10) % 3) {
                    case 1 -> BossShadowEntity.BossType.PRIESTESS;
                    case 2 -> BossShadowEntity.BossType.EMPEROR;
                    default -> BossShadowEntity.BossType.HANGED_MAN;
                };
                guardian.setBossType(type);
                guardian.setPersistenceRequired();
                level.addFreshEntity(guardian);
            }
        }

        int shadowCount = (floor % 10 == 0) ? 2 : 3 + rand.nextInt(2);
        double[][] offsets = {{-4.5, -2.5}, {4.5, -2.5}, {-3.5, -6.5}, {3.5, -6.5}};
        for (int i = 0; i < shadowCount; i++) {
            ShadowEntity shadow = ModEntities.SHADOW.get().create(level);
            if (shadow != null) {
                shadow.setPos(cx + offsets[i][0], ARENA_Y + 1.0, offsets[i][1]);
                int tier = Math.max(1, Math.min(13, baseTier + rand.nextInt(2)));
                shadow.setTierAndFloor(tier, floor);
                shadow.setPersistenceRequired();
                level.addFreshEntity(shadow);
            }
        }

        if (rand.nextFloat() < 0.15f) {
            GoldenHandEntity hand = ModEntities.GOLDEN_HAND.get().create(level);
            if (hand != null) {
                hand.setPos(cx + 0.5, ARENA_Y + 1.0, -4.5);
                hand.setRank(baseTier);
                hand.setPersistenceRequired();
                level.addFreshEntity(hand);
            }
        }
    }
}
