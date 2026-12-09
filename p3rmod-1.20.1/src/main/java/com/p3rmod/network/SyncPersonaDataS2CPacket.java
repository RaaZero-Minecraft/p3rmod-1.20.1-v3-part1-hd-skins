package com.p3rmod.network;

import com.p3rmod.capability.PlayerPersonaProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncPersonaDataS2CPacket {
    private final CompoundTag dataTag;

    public SyncPersonaDataS2CPacket(CompoundTag dataTag) {
        this.dataTag = dataTag;
    }

    public static void encode(SyncPersonaDataS2CPacket msg, FriendlyByteBuf buf) {
        buf.writeNbt(msg.dataTag);
    }

    public static SyncPersonaDataS2CPacket decode(FriendlyByteBuf buf) {
        return new SyncPersonaDataS2CPacket(buf.readNbt());
    }

    public static void handle(SyncPersonaDataS2CPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            if (Minecraft.getInstance().player != null && msg.dataTag != null) {
                Minecraft.getInstance().player.getCapability(PlayerPersonaProvider.PLAYER_PERSONA)
                        .ifPresent(cap -> cap.loadNBT(msg.dataTag));
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
