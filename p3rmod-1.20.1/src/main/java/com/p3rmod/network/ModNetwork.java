package com.p3rmod.network;

import com.p3rmod.P3RMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel INSTANCE = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(P3RMod.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static int packetId = 0;

    public static void register() {
        INSTANCE.messageBuilder(SyncPersonaDataS2CPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(SyncPersonaDataS2CPacket::decode)
                .encoder(SyncPersonaDataS2CPacket::encode)
                .consumerMainThread(SyncPersonaDataS2CPacket::handle)
                .add();

        INSTANCE.messageBuilder(PersonaActionC2SPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .decoder(PersonaActionC2SPacket::decode)
                .encoder(PersonaActionC2SPacket::encode)
                .consumerMainThread(PersonaActionC2SPacket::handle)
                .add();

        INSTANCE.messageBuilder(DamagePopupS2CPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(DamagePopupS2CPacket::decode)
                .encoder(DamagePopupS2CPacket::encode)
                .consumerMainThread(DamagePopupS2CPacket::handle)
                .add();

        INSTANCE.messageBuilder(DarkHourFogS2CPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(DarkHourFogS2CPacket::decode)
                .encoder(DarkHourFogS2CPacket::encode)
                .consumerMainThread(DarkHourFogS2CPacket::handle)
                .add();
    }

    public static <MSG> void sendToServer(MSG message) {
        INSTANCE.sendToServer(message);
    }

    public static <MSG> void sendToPlayer(MSG message, ServerPlayer player) {
        INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), message);
    }
}
