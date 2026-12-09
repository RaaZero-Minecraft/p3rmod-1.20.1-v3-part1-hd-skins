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
import com.p3rmod.world.P3RWorldSavedData;
import com.p3rmod.world.TartarusManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class P3RCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("p3r").requires(src -> src.hasPermission(2))
                .then(Commands.literal("givepersona").then(Commands.argument("id", StringArgumentType.word())
                        .executes(ctx -> givePersona(ctx.getSource(), StringArgumentType.getString(ctx, "id"), -1))
                        .then(Commands.argument("level", IntegerArgumentType.integer(1,99)).executes(ctx -> givePersona(ctx.getSource(), StringArgumentType.getString(ctx,"id"), IntegerArgumentType.getInteger(ctx,"level"))))))
                .then(Commands.literal("summonshadow").then(Commands.argument("tier", IntegerArgumentType.integer(1,13)).executes(ctx -> summonShadow(ctx.getSource(), IntegerArgumentType.getInteger(ctx,"tier")))))
                .then(Commands.literal("summongoldenhand").executes(ctx -> summonGoldenHand(ctx.getSource(),5)).then(Commands.argument("rank", IntegerArgumentType.integer(1,13)).executes(ctx -> summonGoldenHand(ctx.getSource(),IntegerArgumentType.getInteger(ctx,"rank")))))
                .then(Commands.literal("summonboss").then(Commands.argument("type", StringArgumentType.word()).executes(ctx -> summonBoss(ctx.getSource(),StringArgumentType.getString(ctx,"type")))))
                .then(Commands.literal("tartarus")
                        .then(Commands.literal("enter").executes(ctx -> { if (ctx.getSource().getEntity() instanceof ServerPlayer sp) TartarusManager.enterTartarus(sp); return 1; }))
                        .then(Commands.literal("exit").executes(ctx -> { if (ctx.getSource().getEntity() instanceof ServerPlayer sp) TartarusManager.exitTartarus(sp); return 1; }))
                        .then(Commands.literal("floor").then(Commands.argument("num", IntegerArgumentType.integer(1,263)).executes(ctx -> { if (ctx.getSource().getEntity() instanceof ServerPlayer sp) { int floor=IntegerArgumentType.getInteger(ctx,"num"); if (!TartarusManager.isInTartarus(sp.level())) TartarusManager.enterTartarus(sp); TartarusManager.goToFloor(sp,floor); } return 1; }))))
                .then(Commands.literal("sealdarkhour").executes(ctx -> { if (ctx.getSource().getServer() != null) P3RWorldSavedData.get(ctx.getSource().getServer().overworld()).sealDarkHour(); ctx.getSource().sendSuccess(() -> Component.literal("影時間を封印しました。"),true); return 1; }))
                .then(Commands.literal("resetdarkhour").executes(ctx -> { if (ctx.getSource().getServer() != null) P3RWorldSavedData.get(ctx.getSource().getServer().overworld()).resetForTesting(); ctx.getSource().sendSuccess(() -> Component.literal("影時間封印を解除しました。"),true); return 1; }))
                .then(Commands.literal("maxgauge").executes(ctx -> maxGauge(ctx.getSource()))));
    }

    private static int givePersona(CommandSourceStack src, String id, int level) { if (!(src.getEntity() instanceof ServerPlayer player)) return 0; PersonaSpecies species=PersonaSpecies.byId(id); int lvl=level>0?level:species.getBaseLevel(); player.getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(data -> { data.addOrFusePersona(new PersonaInstance(species,lvl)); PersonaPlayerBuffManager.invalidateCache(player); PersonaPlayerBuffManager.syncPlayerAttributes(player); ModNetwork.sendToPlayer(new SyncPersonaDataS2CPacket(data.saveNBT()),player); src.sendSuccess(() -> Component.literal("ペルソナ付与: "+species.getJapaneseName()),false); }); return 1; }
    private static int summonShadow(CommandSourceStack src,int tier){ net.minecraft.server.level.ServerLevel level=src.getLevel(); ShadowEntity e=ModEntities.SHADOW.get().create(level); if(e!=null){e.setPos(src.getPosition());e.setTier(tier);level.addFreshEntity(e);} return 1; }
    private static int summonGoldenHand(CommandSourceStack src,int rank){ net.minecraft.server.level.ServerLevel level=src.getLevel(); GoldenHandEntity e=ModEntities.GOLDEN_HAND.get().create(level); if(e!=null){e.setPos(src.getPosition());e.setRank(rank);level.addFreshEntity(e);} return 1; }
    private static int summonBoss(CommandSourceStack src,String type){ net.minecraft.server.level.ServerLevel level=src.getLevel(); BossShadowEntity e=ModEntities.BOSS_SHADOW.get().create(level); if(e!=null){e.setPos(src.getPosition());e.setBossType(BossShadowEntity.BossType.byId(type));level.addFreshEntity(e);} return 1; }
    private static int maxGauge(CommandSourceStack src){ if(src.getEntity() instanceof ServerPlayer player) player.getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(data->{data.setCurrentSp(data.getMaxSp());data.setTheurgyGauge(100);ModNetwork.sendToPlayer(new SyncPersonaDataS2CPacket(data.saveNBT()),player);}); return 1; }
}
