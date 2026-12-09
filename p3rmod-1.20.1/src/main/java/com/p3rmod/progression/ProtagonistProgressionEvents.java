package com.p3rmod.progression;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.p3rmod.P3RMod;
import com.p3rmod.capability.PlayerPersonaProvider;
import com.p3rmod.entity.BossShadowEntity;
import com.p3rmod.entity.GoldenHandEntity;
import com.p3rmod.world.TartarusManager;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = P3RMod.MODID)
public final class ProtagonistProgressionEvents {
    private ProtagonistProgressionEvents() {}

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("p3r")
                .then(Commands.literal("status").executes(ctx -> {
                    ProtagonistProgressionSystem.sendStatus(ctx.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("stat")
                        .then(Commands.argument("name", StringArgumentType.word())
                                .then(Commands.argument("points", IntegerArgumentType.integer(1, 99))
                                        .executes(ctx -> {
                                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                                            String name = StringArgumentType.getString(ctx, "name");
                                            int points = IntegerArgumentType.getInteger(ctx, "points");
                                            if (ProtagonistProgressionSystem.allocate(player, name, points)) {
                                                ProtagonistProgressionSystem.sendStatus(player);
                                            }
                                            return 1;
                                        })))));
    }

    @SubscribeEvent
    public static void onProtagonistKill(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        if (!TartarusManager.isInTartarus(player.level())) return;

        int floor = player.getCapability(PlayerPersonaProvider.PLAYER_PERSONA)
                .map(data -> data.getCurrentTartarusFloor()).orElse(1);
        int enemyLevel = Math.max(1, Math.min(P3RExperienceTable.MAX_LEVEL - 1,
                1 + (floor - 1) * 249 / 262));
        int base = P3RExperienceTable.getShadowExp(enemyLevel);
        int award = base;
        if (event.getEntity() instanceof GoldenHandEntity) {
            award = base * 4;
        } else if (event.getEntity() instanceof BossShadowEntity boss) {
            award = Math.max(base * 12, boss.getBossType().personaExpReward * 2);
        }
        ProtagonistProgressionSystem.grantBattleExp(player, award, event.getEntity().getName().getString());
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) ProtagonistProgressionSystem.applyAttributes(player);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) ProtagonistProgressionSystem.applyAttributes(player);
    }
}
