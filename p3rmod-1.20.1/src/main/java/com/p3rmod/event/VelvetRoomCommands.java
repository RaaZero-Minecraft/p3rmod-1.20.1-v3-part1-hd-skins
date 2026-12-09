package com.p3rmod.event;

import com.p3rmod.P3RMod;
import com.p3rmod.capability.PlayerPersonaProvider;
import com.p3rmod.item.ModItems;
import com.p3rmod.world.TartarusManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.commands.Commands;

@Mod.EventBusSubscriber(modid = P3RMod.MODID)
public final class VelvetRoomCommands {
    private VelvetRoomCommands() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("p3r")
                .then(Commands.literal("velvet")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            if (!TartarusManager.isInTartarus(player.level())) {
                                if (!hasKey(player)) {
                                    player.sendSystemMessage(Component.literal("§cベルベットルームの鍵が必要です。"));
                                    return 0;
                                }
                                TartarusManager.enterTartarus(player);
                            } else {
                                TartarusManager.exitTartarus(player);
                            }
                            return 1;
                        })));
    }

    private static boolean hasKey(ServerPlayer player) {
        for (var stack : player.getInventory().items) if (stack.is(ModItems.VELVET_ROOM_KEY.get())) return true;
        return false;
    }
}
