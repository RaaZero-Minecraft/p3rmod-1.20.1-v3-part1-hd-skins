package com.p3rmod.world;

import com.p3rmod.P3RMod;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public class DarkHourFogHandler {
    private static final long MIDNIGHT_START = 18000L;
    private static final long MIDNIGHT_END = 18100L;

    public static boolean isMidnight(ServerLevel level) {
        long time = level.getDayTime() % 24000L;
        return time >= MIDNIGHT_START && time <= MIDNIGHT_END;
    }

    public static void tick(ServerLevel level) {
        if (!level.dimension().location().getNamespace().equals("minecraft")) return;
        if (!level.dimension().location().getPath().equals("overworld")) return;

        P3RWorldSavedData data = P3RWorldSavedData.get(level);
        if (data.isNyxAvatarDefeated()) return;
        if (!isMidnight(level)) return;

        long day = level.getDayTime() / 24000L;
        for (ServerPlayer player : level.players()) {
            if (player.tickCount % 20 != 0) continue;
            level.sendParticles(ParticleTypes.SQUID_INK,
                    player.getX(), player.getY() + 1.0, player.getZ(),
                    8, 4.0, 1.5, 4.0, 0.01);
            level.playSound(null, player.blockPosition(), SoundEvents.BELL_RESONATE,
                    SoundSource.AMBIENT, 0.35f, 0.55f);
            player.displayClientMessage(Component.literal("§2§l【影時間】 §7深夜0時の緑色の霧が世界を覆う……§r"), true);
        }
    }

    public static void sealDarkHour(ServerLevel overworld) {
        P3RWorldSavedData.get(overworld).sealDarkHour();
        for (ServerPlayer player : overworld.players()) {
            player.sendSystemMessage(Component.literal("§6§l影時間封印 §fニュクス・アバター討伐により影時間は永久に封印された。"));
        }
    }
}
