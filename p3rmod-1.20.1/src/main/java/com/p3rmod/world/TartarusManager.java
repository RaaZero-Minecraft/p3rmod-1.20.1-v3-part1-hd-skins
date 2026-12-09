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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

public class TartarusManager {
    public static final ResourceKey<Level> TARTARUS_KEY =
            ResourceKey.create(Registries.DIMENSION, new ResourceLocation(P3RMod.MODID, "tartarus"));

    private static final int ARENA_Y = 64;
    private static final int MAX_FLOOR = 263;

    public static boolean isInTartarus(Level level) {
        return level != null && level.dimension().equals(TARTARUS_KEY);
    }

    public static boolean isShadowMob(Entity entity) {
        return entity instanceof ShadowEntity
                || entity instanceof GoldenHandEntity
                || entity instanceof BossShadowEntity
                || entity instanceof TakayaEntity
                || entity instanceof JinEntity
                || entity instanceof ChidoriEntity;
    }

    public static boolean isAllowedInTartarus(Entity entity) {
        return entity instanceof Player
                || isShadowMob(entity)
                || entity instanceof PersonaEntity
                || entity instanceof ItemEntity
                || entity instanceof ExperienceOrb
                || entity instanceof LightningBolt
                || entity instanceof Projectile;
    }

    public static void purgeForeignEntities(ServerLevel tartarus) {
        if (!isInTartarus(tartarus)) return;
        for (Entity entity : tartarus.getAllEntities()) {
            if (!isAllowedInTartarus(entity)) entity.discard();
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
                data.setReturnLocation(player.level().dimension().location().toString(),
                        player.getX(), player.getY(), player.getZ());
            }
            int floor = TartarusTowerManager.clamp(data.getSavedTartarusFloor());
            data.setCurrentTartarusFloor(floor);
            if (!hasReturnKey(player)) {
                ItemStack key = new ItemStack(ModItems.TARTARUS_KEY.get());
                if (!player.getInventory().add(key)) player.drop(key, false);
            }
            int cx = getArenaCenterX(player);
            buildFloor(tartarus, player, cx, floor);
            player.teleportTo(tartarus, cx + 0.5, ARENA_Y + 1.0, 0.5, 180.0f, 0.0f);
            tartarus.playSound(null, player.blockPosition(), SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.7f, 1.2f);
            ModNetwork.sendToPlayer(new SyncPersonaDataS2CPacket(data.saveNBT()), player);
        });
    }

    public static void goToFloor(ServerPlayer player, int targetFloor) {
        if (!(player.level() instanceof ServerLevel tartarus) || !isInTartarus(tartarus)) return;
        int floor = TartarusTowerManager.clamp(targetFloor);
        player.getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(data -> {
            data.setCurrentTartarusFloor(floor);
            int cx = getArenaCenterX(player);
            buildFloor(tartarus, player, cx, floor);
            player.teleportTo(tartarus, cx + 0.5, ARENA_Y + 1.0, 0.5, 180.0f, 0.0f);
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
            if (destLevel == null) destLevel = server.overworld();
            player.teleportTo(destLevel, data.getReturnX(), data.getReturnY(), data.getReturnZ(), player.getYRot(), player.getXRot());
            destLevel.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 1.1f);
            ModNetwork.sendToPlayer(new SyncPersonaDataS2CPacket(data.saveNBT()), player);
        });
    }

    public static boolean hasReturnKey(Player player) {
        if (player.getOffhandItem().is(ModItems.TARTARUS_KEY.get())) return true;
        for (ItemStack stack : player.getInventory().items) {
            if (!stack.isEmpty() && stack.is(ModItems.TARTARUS_KEY.get())) return true;
        }
        return false;
    }

    private static void clearArenaEntities(ServerLevel level, int cx) {
        AABB area = new AABB(cx - 30, ARENA_Y - 5, -30, cx + 30, ARENA_Y + 30, 30);
        for (Entity entity : level.getEntitiesOfClass(Entity.class, area,
                entity -> !(entity instanceof Player) && !(entity instanceof PersonaEntity))) {
            entity.discard();
        }
    }

    public static int getRemainingPortalEnemies(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level) || !isInTartarus(level)) return 0;
        int cx = getArenaCenterX(player);
        AABB area = new AABB(cx - 24, ARENA_Y - 2, -24, cx + 24, ARENA_Y + 20, 24);
        int count = 0;
        for (Entity entity : level.getEntitiesOfClass(Entity.class, area)) {
            if (isShadowMob(entity) && entity.isAlive()) count++;
        }
        return count;
    }

    public static void highlightRemainingEnemies(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) return;
        int cx = getArenaCenterX(player);
        AABB area = new AABB(cx - 24, ARENA_Y - 2, -24, cx + 24, ARENA_Y + 20, 24);
        for (Entity entity : level.getEntitiesOfClass(Entity.class, area)) {
            if (isShadowMob(entity) && entity.isAlive()) {
                entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0, false, false));
            }
        }
    }

    private static void buildFloor(ServerLevel level, ServerPlayer player, int cx, int floor) {
        clearArenaEntities(level, cx);

        boolean nyxFloor = floor == 263;
        boolean bossFloor = floor % 10 == 0 || nyxFloor;

        BlockState floorMain;
        BlockState wallMain;
        BlockState accent;
        BlockState pillar;
        TartarusTowerManager.Block block = TartarusTowerManager.Block.ofFloor(floor);
        switch (block) {
            case ARQA -> { floorMain = Blocks.RED_NETHER_BRICKS.defaultBlockState(); wallMain = Blocks.NETHER_BRICKS.defaultBlockState(); accent = Blocks.CRIMSON_NYLIUM.defaultBlockState(); pillar = Blocks.CHISELED_RED_SANDSTONE.defaultBlockState(); }
            case YABBASHAH -> { floorMain = Blocks.DEEPSLATE_TILES.defaultBlockState(); wallMain = Blocks.DEEPSLATE_BRICKS.defaultBlockState(); accent = Blocks.AMETHYST_BLOCK.defaultBlockState(); pillar = Blocks.CHISELED_DEEPSLATE.defaultBlockState(); }
            case TZIAH -> { floorMain = Blocks.SANDSTONE.defaultBlockState(); wallMain = Blocks.SMOOTH_SANDSTONE.defaultBlockState(); accent = Blocks.DARK_PRISMARINE.defaultBlockState(); pillar = Blocks.CHISELED_SANDSTONE.defaultBlockState(); }
            case HARABA -> { floorMain = Blocks.QUARTZ_BRICKS.defaultBlockState(); wallMain = Blocks.PRISMARINE_BRICKS.defaultBlockState(); accent = Blocks.SEA_LANTERN.defaultBlockState(); pillar = Blocks.QUARTZ_PILLAR.defaultBlockState(); }
            case ADAMAH -> { floorMain = Blocks.END_STONE_BRICKS.defaultBlockState(); wallMain = Blocks.OBSIDIAN.defaultBlockState(); accent = Blocks.PURPLE_STAINED_GLASS.defaultBlockState(); pillar = Blocks.PURPUR_PILLAR.defaultBlockState(); }
            default -> { floorMain = Blocks.MOSSY_STONE_BRICKS.defaultBlockState(); wallMain = Blocks.MOSSY_COBBLESTONE.defaultBlockState(); accent = Blocks.MOSS_BLOCK.defaultBlockState(); pillar = Blocks.STONE_BRICK_WALL.defaultBlockState(); }
        }

        if (bossFloor) buildBossArena(level, cx, floor, floorMain, wallMain, accent, pillar, nyxFloor);
        else buildMaze(level, cx, floor, floorMain, wallMain, accent, pillar);

        player.sendSystemMessage(Component.literal("§b[タルタロス 第" + floor + "層] §f" + block.name + "区画 §7" + block.design));
    }

    private static void buildBossArena(ServerLevel level, int cx, int floor,
                                       BlockState floorMain, BlockState wallMain,
                                       BlockState accent, BlockState pillar, boolean nyxFloor) {
        for (int dx = -16; dx <= 16; dx++) {
            for (int dz = -16; dz <= 16; dz++) {
                for (int dy = 0; dy <= 10; dy++) {
                    BlockPos pos = new BlockPos(cx + dx, ARENA_Y + dy, dz);
                    boolean inside = Math.abs(dx) <= 16 && Math.abs(dz) <= 16;
                    if (!inside) continue;
                    if (dy == 0) {
                        level.setBlock(pos, ((dx == 0 || dz == 0) ? accent : floorMain), 2);
                    } else if (dy <= 8 && (Math.abs(dx) == 16 || Math.abs(dz) == 16)) {
                        level.setBlock(pos, wallMain, 2);
                    } else if (dy == 9) {
                        level.setBlock(pos, floorMain, 2);
                    } else {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }

        for (int dx : new int[]{-11, 11}) {
            for (int dz : new int[]{-11, 11}) {
                for (int dy = 1; dy <= 8; dy++) {
                    level.setBlock(new BlockPos(cx + dx, ARENA_Y + dy, dz), pillar, 2);
                }
            }
        }

        if (nyxFloor) {
            BossShadowEntity nyx = ModEntities.BOSS_SHADOW.get().create(level);
            if (nyx != null) {
                nyx.setPos(cx + 0.5, ARENA_Y + 1.0, -5.5);
                nyx.setBossType(BossShadowEntity.BossType.NYX_AVATAR);
                nyx.setPersistenceRequired();
                level.addFreshEntity(nyx);
            }
        } else if (floor % 10 == 0) {
            spawnBossFloorEnemies(level, cx, floor);
        }
        placeClockAndPortal(level, cx, floor);
    }

    private static void buildMaze(ServerLevel level, int cx, int floor,
                                  BlockState floorMain, BlockState wallMain,
                                  BlockState accent, BlockState pillar) {
        RandomSource random = level.getRandom();

        for (int dx = -22; dx <= 22; dx++) {
            for (int dz = -22; dz <= 22; dz++) {
                boolean border = Math.abs(dx) == 22 || Math.abs(dz) == 22;
                for (int dy = 0; dy <= 8; dy++) {
                    BlockPos pos = new BlockPos(cx + dx, ARENA_Y + dy, dz);
                    if (dy == 0) level.setBlock(pos, ((dx + dz) % 7 == 0 ? accent : floorMain), 2);
                    else if (dy <= 6 && border) level.setBlock(pos, wallMain, 2);
                    else if (dy == 7) level.setBlock(pos, floorMain, 2);
                    else level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }

        boolean[][] open = new boolean[45][45];
        int ox = 22;
        int oz = 22;

        for (int x = -8; x <= 8; x++) for (int z = -8; z <= 8; z++) open[ox + x][oz + z] = true;

        for (int room = 0; room < 6 + random.nextInt(2); room++) {
            int rx = random.nextInt(31) - 15;
            int rz = random.nextInt(31) - 15;
            for (int x = rx - 3; x <= rx + 3; x++) {
                for (int z = rz - 3; z <= rz + 3; z++) open[ox + x][oz + z] = true;
            }
        }

        for (int i = -21; i <= 21; i += 7) {
            for (int z = -22; z <= 22; z++) open[ox + i][oz + z] = true;
            for (int x = -22; x <= 22; x++) open[ox + x][oz + i] = true;
        }

        for (int x = 0; x < 45; x++) {
            for (int z = 0; z < 45; z++) {
                if (!open[x][z]) {
                    for (int dy = 1; dy <= 6; dy++) {
                        level.setBlock(new BlockPos(cx + x - 22, ARENA_Y + dy, z - 22), wallMain, 2);
                    }
                } else {
                    for (int dy = 1; dy <= 6; dy++) {
                        level.setBlock(new BlockPos(cx + x - 22, ARENA_Y + dy, z - 22), Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }

        int[][] pillarOffsets = {{-17,-17},{17,-17},{-17,17},{17,17}};
        for (int[] offset : pillarOffsets) {
            for (int dy = 1; dy <= 7; dy++) {
                level.setBlock(new BlockPos(cx + offset[0], ARENA_Y + dy, offset[1]), pillar, 2);
            }
        }

        placeClockAndPortal(level, cx, floor);
        spawnMazeEnemies(level, cx, floor);
    }

    private static void placeClockAndPortal(ServerLevel level, int cx, int floor) {
        if (TartarusTowerManager.isClockFloor(floor)) {
            BlockPos clock = new BlockPos(cx - 10, ARENA_Y + 1, 8);
            level.setBlock(clock, ModBlocks.TARTARUS_CLOCK.get().defaultBlockState(), 2);
        }
        BlockPos portal = new BlockPos(cx, ARENA_Y + 1, -19);
        level.setBlock(portal, ModBlocks.TARTARUS_PORTAL.get().defaultBlockState(), 2);
    }

    private static void spawnMazeEnemies(ServerLevel level, int cx, int floor) {
        RandomSource random = level.getRandom();
        int tier = Math.max(1, Math.min(13, 1 + floor / 20));
        int count = 4 + random.nextInt(3);
        for (int i = 0; i < count; i++) {
            ShadowEntity shadow = ModEntities.SHADOW.get().create(level);
            if (shadow != null) {
                int x = random.nextInt(35) - 17;
                int z = random.nextInt(35) - 17;
                shadow.setPos(cx + x + 0.5, ARENA_Y + 1.0, z + 0.5);
                shadow.setTierAndFloor(tier, floor);
                shadow.setPersistenceRequired();
                level.addFreshEntity(shadow);
            }
        }
        if (random.nextFloat() < 0.18f) {
            GoldenHandEntity hand = ModEntities.GOLDEN_HAND.get().create(level);
            if (hand != null) {
                hand.setPos(cx + 0.5, ARENA_Y + 1.0, -10.5);
                hand.setRank(tier);
                hand.setPersistenceRequired();
                level.addFreshEntity(hand);
            }
        }
    }

    private static void spawnBossFloorEnemies(ServerLevel level, int cx, int floor) {
        BossShadowEntity boss = ModEntities.BOSS_SHADOW.get().create(level);
        if (boss != null) {
            boss.setPos(cx + 0.5, ARENA_Y + 1.0, -5.5);
            boss.setBossType(switch ((floor / 10) % 3) {
                case 1 -> BossShadowEntity.BossType.PRIESTESS;
                case 2 -> BossShadowEntity.BossType.EMPEROR;
                default -> BossShadowEntity.BossType.HANGED_MAN;
            });
            boss.setPersistenceRequired();
            level.addFreshEntity(boss);
        }
        for (int i = 0; i < 3; i++) {
            ShadowEntity shadow = ModEntities.SHADOW.get().create(level);
            if (shadow != null) {
                shadow.setPos(cx + (i - 1) * 4.5, ARENA_Y + 1.0, 5.5);
                shadow.setTierAndFloor(Math.max(1, Math.min(13, 1 + floor / 20)), floor);
                shadow.setPersistenceRequired();
                level.addFreshEntity(shadow);
            }
        }
    }
}
