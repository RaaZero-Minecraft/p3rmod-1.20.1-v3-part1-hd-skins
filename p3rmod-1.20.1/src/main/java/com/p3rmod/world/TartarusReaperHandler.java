package com.p3rmod.world;

import com.p3rmod.P3RMod;
import com.p3rmod.entity.BossShadowEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = P3RMod.MODID)
public class TartarusReaperHandler {
    @SubscribeEvent
    public static void onReaperStatusCheck(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof BossShadowEntity boss)) return;
        if (!(boss.level() instanceof ServerLevel level)) return;
        if (boss.getBossType() != BossShadowEntity.BossType.NYX_AVATAR) return;
        if (level.dimension().equals(TartarusManager.TARTARUS_KEY)) {
            DarkHourFogHandler.sealDarkHour(level.getServer().overworld());
        }
    }
}
