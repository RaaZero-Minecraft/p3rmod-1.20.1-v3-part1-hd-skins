package com.p3rmod.world;

import com.p3rmod.P3RMod;
import com.p3rmod.network.DarkHourFogS2CPacket;
import com.p3rmod.network.ModNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = P3RMod.MODID)
public final class DarkHourFogSyncHandler {
    private static final Map<UUID, Boolean> LAST_STATE = new HashMap<>();

    private DarkHourFogSyncHandler() {}

    private static boolean shouldFog(ServerPlayer player) {
        if (!player.level().dimension().equals(net.minecraft.world.level.Level.OVERWORLD)) return false;
        if (P3RWorldSavedData.get(player.serverLevel()).isNyxAvatarDefeated()) return false;
        long time = player.serverLevel().getDayTime() % 24000L;
        // Midnight to dawn, wrapping through the end/start of Minecraft's day cycle.
        return time >= 18000L || time < 13000L;
    }

    private static void sync(ServerPlayer player, boolean force) {
        boolean active = shouldFog(player);
        Boolean previous = LAST_STATE.get(player.getUUID());
        if (force || previous == null || previous != active) {
            ModNetwork.sendToPlayer(new DarkHourFogS2CPacket(active), player);
            LAST_STATE.put(player.getUUID(), active);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide
                || !(event.player instanceof ServerPlayer player) || player.tickCount % 20 != 0) return;
        sync(player, false);
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) sync(player, true);
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        LAST_STATE.remove(event.getEntity().getUUID());
    }
}
