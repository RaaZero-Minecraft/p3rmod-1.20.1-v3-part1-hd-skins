package com.p3rmod.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.p3rmod.capability.PlayerPersonaProvider;
import com.p3rmod.core.PersonaInstance;
import com.p3rmod.core.PersonaPlayerBuffManager;
import com.p3rmod.core.PersonaSpecies;
import com.p3rmod.entity.*;
import com.p3rmod.network.ModNetwork;
import com.p3rmod.network.SyncPersonaDataS2CPacket;
import com.p3rmod.world.TartarusManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public class P3RCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("p3r")
                .requires(src -> src.hasPermission(2))
                .then(Commands.literal("givepersona")
                        .then(Commands.argument("id", StringArgumentType.word())
                                .executes(ctx -> givePersona(ctx.getSource(), StringArgumentType.getString(ctx, "id"), -1))
                                .then(Commands.argument("level", IntegerArgumentType.integer(1, 99))
                                        .executes(ctx -> givePersona(ctx.getSource(),
                                                StringArgumentType.getString(ctx, "id"),
                                                IntegerArgumentType.getInteger(ctx, "level"))))))
                .then(Commands.literal("summonshadow")
                        .then(Commands.argument("tier", IntegerArgumentType.integer(1, 13))
                                .executes(ctx -> summonShadow(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "tier")))))
                .then(Commands.literal("summongoldenhand")
                        .executes(ctx -> summonGoldenHand(ctx.getSource(), 5))
                        .then(Commands.argument("rank", IntegerArgumentType.integer(1, 13))
                                .executes(ctx -> summonGoldenHand(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "rank")))))
                .then(Commands.literal("summonboss")
                        .then(Commands.argument("type", StringArgumentType.word())
                                .executes(ctx -> summonBoss(ctx.getSource(), StringArgumentType.getString(ctx, "type")))))
                .then(Commands.literal("summonstrega")
                        .then(Commands.argument("member", StringArgumentType.word())
                                .executes(ctx -> summonStrega(ctx.getSource(), StringArgumentType.getString(ctx, "member")))))
                .then(Commands.literal("summonsees")
                        .then(Commands.argument("member", StringArgumentType.word())
                                .executes(ctx -> summonSees(ctx.getSource(), StringArgumentType.getString(ctx, "member")))))
                .then(Commands.literal("tartarus")
                        .then(Commands.literal("enter")
                                .executes(ctx -> {
                                    if (ctx.getSource().getEntity() instanceof ServerPlayer sp) {
                                        TartarusManager.enterTartarus(sp);
                                    }
                                    return 1;
                                }))
                        .then(Commands.literal("exit")
                                .executes(ctx -> {
                                    if (ctx.getSource().getEntity() instanceof ServerPlayer sp) {
                                        TartarusManager.exitTartarus(sp);
                                    }
                                    return 1;
                                }))
                        .then(Commands.literal("floor")
                                .then(Commands.argument("num", IntegerArgumentType.integer(1, 100))
                                        .executes(ctx -> {
                                            if (ctx.getSource().getEntity() instanceof ServerPlayer sp) {
                                                int fl = IntegerArgumentType.getInteger(ctx, "num");
                                                if (!TartarusManager.isInTartarus(sp.level())) {
                                                    TartarusManager.enterTartarus(sp);
                                                }
                                                TartarusManager.goToFloor(sp, fl);
                                            }
                                            return 1;
                                        }))))
                .then(Commands.literal("maxgauge")
                        .executes(ctx -> maxGauge(ctx.getSource())))
        );
    }

    private static int givePersona(CommandSourceStack src, String id, int level) {
        if (!(src.getEntity() instanceof ServerPlayer player)) return 0;
        PersonaSpecies species = PersonaSpecies.byId(id);
        int lvl = level > 0 ? level : species.getBaseLevel();
        player.getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(data -> {
            data.addOrFusePersona(new PersonaInstance(species, lvl));
            PersonaPlayerBuffManager.invalidateCache(player);
            PersonaPlayerBuffManager.syncPlayerAttributes(player);
            ModNetwork.sendToPlayer(new SyncPersonaDataS2CPacket(data.saveNBT()), player);
            src.sendSuccess(() -> Component.literal("§bペルソナ付与: " + species.getJapaneseName() + " (Lv." + lvl + ")"), false);
        });
        return 1;
    }

    private static int summonShadow(CommandSourceStack src, int tier) {
        ServerLevel level = src.getLevel();
        ShadowEntity shadow = ModEntities.SHADOW.get().create(level);
        if (shadow != null) {
            shadow.setPos(src.getPosition());
            shadow.setTier(tier);
            level.addFreshEntity(shadow);
            src.sendSuccess(() -> Component.literal("§5シャドウ Tier " + tier + " を召喚しました"), false);
        }
        return 1;
    }

    private static int summonGoldenHand(CommandSourceStack src, int rank) {
        ServerLevel level = src.getLevel();
        GoldenHandEntity hand = ModEntities.GOLDEN_HAND.get().create(level);
        if (hand != null) {
            hand.setPos(src.getPosition());
            hand.setRank(rank);
            level.addFreshEntity(hand);
            src.sendSuccess(() -> Component.literal("§6金色の手 Rank " + rank + " を召喚しました"), false);
        }
        return 1;
    }

    private static int summonBoss(CommandSourceStack src, String typeId) {
        ServerLevel level = src.getLevel();
        BossShadowEntity boss = ModEntities.BOSS_SHADOW.get().create(level);
        if (boss != null) {
            boss.setPos(src.getPosition());
            boss.setBossType(BossShadowEntity.BossType.byId(typeId));
            level.addFreshEntity(boss);
            src.sendSuccess(() -> Component.literal("§b大型シャドウを召喚しました: " + boss.getBossType().title), false);
        }
        return 1;
    }

    private static int summonStrega(CommandSourceStack src, String memberId) {
        ServerLevel level = src.getLevel();
        switch (memberId.toLowerCase()) {
            case "jin" -> {
                JinEntity e = ModEntities.JIN.get().create(level);
                if (e != null) { e.setPos(src.getPosition()); level.addFreshEntity(e); }
            }
            case "chidori" -> {
                ChidoriEntity e = ModEntities.CHIDORI.get().create(level);
                if (e != null) { e.setPos(src.getPosition()); level.addFreshEntity(e); }
            }
            default -> {
                TakayaEntity e = ModEntities.TAKAYA.get().create(level);
                if (e != null) { e.setPos(src.getPosition()); level.addFreshEntity(e); }
            }
        }
        src.sendSuccess(() -> Component.literal("§dストレガを召喚しました: " + memberId), false);
        return 1;
    }

    private static int summonSees(CommandSourceStack src, String memberId) {
        ServerLevel level = src.getLevel();
        SeesMemberEntity entity = switch (memberId.toLowerCase()) {
            case "junpei" -> ModEntities.SEES_JUNPEI.get().create(level);
            case "akihiko" -> ModEntities.SEES_AKIHIKO.get().create(level);
            case "mitsuru" -> ModEntities.SEES_MITSURU.get().create(level);
            case "fuuka" -> ModEntities.SEES_FUUKA.get().create(level);
            case "aigis" -> ModEntities.SEES_AIGIS.get().create(level);
            case "koromaru" -> ModEntities.SEES_KOROMARU.get().create(level);
            case "ken" -> ModEntities.SEES_KEN.get().create(level);
            case "shinjiro" -> ModEntities.SEES_SHINJIRO.get().create(level);
            default -> ModEntities.SEES_YUKARI.get().create(level);
        };
        if (entity != null) {
            entity.setPos(src.getPosition());
            level.addFreshEntity(entity);
            src.sendSuccess(() -> Component.literal("§bS.E.E.S.メンバーを召喚しました: " + entity.getRole().displayName), false);
        }
        return 1;
    }

    private static int maxGauge(CommandSourceStack src) {
        if (src.getEntity() instanceof ServerPlayer player) {
            player.getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(data -> {
                data.setCurrentSp(data.getMaxSp());
                data.setTheurgyGauge(100);
                ModNetwork.sendToPlayer(new SyncPersonaDataS2CPacket(data.saveNBT()), player);
            });
        }
        return 1;
    }
}
