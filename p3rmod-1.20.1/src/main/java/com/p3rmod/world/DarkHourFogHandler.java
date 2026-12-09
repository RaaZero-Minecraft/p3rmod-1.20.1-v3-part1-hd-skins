package com.p3rmod.world;

import com.p3rmod.P3RMod;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = P3RMod.MODID)
public class DarkHourFogHandler {
    private static final long MIDNIGHT_START = 18000L;
    private static final long MIDNIGHT_END = 18100L;

    public static boolean isMidnight(ServerLevel level) {
        long time = level.getDayTime() % 24000L;
        return time >= MIDNIGHT_START && time <= MIDNIGHT_END;
    }

    public static void tick(ServerLevel level) {
        if (!level.dimension().location().equals(net.minecraft.resources.ResourceLocation.withDefaultNamespace("overworld"))) return;
        P3RWorldSavedData data = P3RWorldSavedData.get(level);
        if (data.isNyxAvatarDefeated() || !isMidnight(level)) return;

        for (ServerPlayer player : level.players()) {
            if (player.tickCount % 20 != 0) continue;
            level.sendParticles(ParticleTypes.COMPOSTER,
                    player.getX(), player.getY() + 1.0, player.getZ(),
                    18, 4.0, 1.2, 4.0, 0.02);
            level.playSound(null, player.blockPosition(), SoundEvents.BELL_RESONATE,
                    SoundSource.AMBIENT, 0.35f, 0.55f);
            player.displayClientMessage(Component.literal("§2§l【影時間】 §a深夜0時の緑色の霧が世界を覆う……"), true);
        }
    }

    public static void sealDarkHour(ServerLevel overworld) {
        P3RWorldSavedData data = P3RWorldSavedData.get(overworld);
        data.sealDarkHour();
        for (ServerPlayer player : overworld.players()) {
            player.sendSystemMessage(Component.literal("§6§l影時間封印 §fニュクス・アバター討伐により影時間は永久に封印された。"));
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel level) tick(level);
    }
}
