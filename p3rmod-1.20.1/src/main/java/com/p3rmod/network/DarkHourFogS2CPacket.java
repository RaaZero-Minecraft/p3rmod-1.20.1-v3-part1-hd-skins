package com.p3rmod.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public final class DarkHourFogS2CPacket {
    private final boolean active;

    public DarkHourFogS2CPacket(boolean active) {
        this.active = active;
    }

    public static void encode(DarkHourFogS2CPacket packet, FriendlyByteBuf buffer) {
        buffer.writeBoolean(packet.active);
    }

    public static DarkHourFogS2CPacket decode(FriendlyByteBuf buffer) {
        return new DarkHourFogS2CPacket(buffer.readBoolean());
    }

    public static void handle(DarkHourFogS2CPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> com.p3rmod.client.ClientDarkHourState.setActive(packet.active)));
        context.setPacketHandled(true);
    }
}
