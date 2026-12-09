package com.p3rmod.world;

import com.p3rmod.P3RMod;
import com.p3rmod.entity.BossShadowEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = P3RMod.MODID)
public class TartarusReaperHandler {
    @SubscribeEvent
    public static void onBossDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof BossShadowEntity boss)) return;
        if (!(boss.level() instanceof ServerLevel level)) return;

        P3RWorldSavedData data = P3RWorldSavedData.get(level);
        if (boss.getBossType() == BossShadowEntity.BossType.NYX_AVATAR) {
            data.sealDarkHour();
            DarkHourFogHandler.sealDarkHour(level.getServer() == null ? level : level.getServer().overworld());
            return;
        }

        if (level.dimension().equals(TartarusManager.TARTARUS_KEY)
                && level.getServer() != null) {
            for (net.minecraft.server.level.ServerPlayer player : level.players()) {
                player.getCapability(com.p3rmod.capability.PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(persona -> {
                    data.markBossFloorDefeated(persona.getCurrentTartarusFloor());
                });
            }
        }
    }
}
