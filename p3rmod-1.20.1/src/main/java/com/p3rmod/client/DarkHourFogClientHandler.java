package com.p3rmod.client;

import com.p3rmod.P3RMod;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = P3RMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class DarkHourFogClientHandler {
    private DarkHourFogClientHandler() {}

    private static boolean shouldTint() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.level != null
                && minecraft.level.dimension().equals(Level.OVERWORLD)
                && ClientDarkHourState.isActive();
    }

    @SubscribeEvent
    public static void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
        if (!shouldTint()) return;
        event.setRed(0.06F);
        event.setGreen(0.34F);
        event.setBlue(0.14F);
    }

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        if (!shouldTint()) return;
        event.setNearPlaneDistance(2.0F);
        event.setFarPlaneDistance(36.0F);
        event.setCanceled(true);
    }
}
