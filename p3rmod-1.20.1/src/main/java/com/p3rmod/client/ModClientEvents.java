package com.p3rmod.client;

import com.p3rmod.P3RMod;
import com.p3rmod.client.renderer.*;
import com.p3rmod.entity.ModEntities;
import com.p3rmod.network.ModNetwork;
import com.p3rmod.network.PersonaActionC2SPacket;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public class ModClientEvents {

    @Mod.EventBusSubscriber(modid = P3RMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ClientModBusEvents {
        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(ModEntities.PERSONA.get(), PersonaRenderer::new);
            event.registerEntityRenderer(ModEntities.SHADOW.get(), ShadowRenderer::new);
            event.registerEntityRenderer(ModEntities.GOLDEN_HAND.get(), GoldenHandRenderer::new);
            event.registerEntityRenderer(ModEntities.BOSS_SHADOW.get(), BossShadowRenderer::new);

            event.registerEntityRenderer(ModEntities.TAKAYA.get(), TakayaRenderer::new);
            event.registerEntityRenderer(ModEntities.JIN.get(), JinRenderer::new);
            event.registerEntityRenderer(ModEntities.CHIDORI.get(), ChidoriRenderer::new);

            event.registerEntityRenderer(ModEntities.SEES_YUKARI.get(), SeesMemberRenderer::new);
            event.registerEntityRenderer(ModEntities.SEES_JUNPEI.get(), SeesMemberRenderer::new);
            event.registerEntityRenderer(ModEntities.SEES_AKIHIKO.get(), SeesMemberRenderer::new);
            event.registerEntityRenderer(ModEntities.SEES_MITSURU.get(), SeesMemberRenderer::new);
            event.registerEntityRenderer(ModEntities.SEES_FUUKA.get(), SeesMemberRenderer::new);
            event.registerEntityRenderer(ModEntities.SEES_AIGIS.get(), SeesMemberRenderer::new);
            event.registerEntityRenderer(ModEntities.SEES_KOROMARU.get(), SeesMemberRenderer::new);
            event.registerEntityRenderer(ModEntities.SEES_KEN.get(), SeesMemberRenderer::new);
            event.registerEntityRenderer(ModEntities.SEES_SHINJIRO.get(), SeesMemberRenderer::new);
        }

        @SubscribeEvent
        public static void registerKeys(RegisterKeyMappingsEvent event) {
            event.register(ModKeyBindings.SUMMON_KEY);
            event.register(ModKeyBindings.CAST_SKILL_KEY);
            event.register(ModKeyBindings.CYCLE_SKILL_KEY);
            event.register(ModKeyBindings.CYCLE_PERSONA_KEY);
            event.register(ModKeyBindings.THEURGY_KEY);
        }

        @SubscribeEvent
        public static void registerOverlays(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("persona_hud", PersonaHudOverlay.HUD_PERSONA);
        }
    }

    @Mod.EventBusSubscriber(modid = P3RMod.MODID, value = Dist.CLIENT)
    public static class ClientForgeBusEvents {
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            while (ModKeyBindings.SUMMON_KEY.consumeClick()) {
                ModNetwork.sendToServer(new PersonaActionC2SPacket(PersonaActionC2SPacket.Action.TOGGLE_SUMMON));
            }
            while (ModKeyBindings.CAST_SKILL_KEY.consumeClick()) {
                ModNetwork.sendToServer(new PersonaActionC2SPacket(PersonaActionC2SPacket.Action.CAST_SKILL));
            }
            while (ModKeyBindings.CYCLE_SKILL_KEY.consumeClick()) {
                ModNetwork.sendToServer(new PersonaActionC2SPacket(PersonaActionC2SPacket.Action.CYCLE_SKILL));
            }
            while (ModKeyBindings.CYCLE_PERSONA_KEY.consumeClick()) {
                ModNetwork.sendToServer(new PersonaActionC2SPacket(PersonaActionC2SPacket.Action.CYCLE_PERSONA));
            }
            while (ModKeyBindings.THEURGY_KEY.consumeClick()) {
                ModNetwork.sendToServer(new PersonaActionC2SPacket(PersonaActionC2SPacket.Action.CAST_THEURGY));
            }
        }
    }
}
