package com.p3rmod.network;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class DamagePopupS2CPacket {
    private final int targetId;
    private final float damage;
    private final boolean weak;

    public DamagePopupS2CPacket(int targetId, float damage, boolean weak) {
        this.targetId = targetId;
        this.damage = damage;
        this.weak = weak;
    }

    public static void encode(DamagePopupS2CPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.targetId);
        buf.writeFloat(msg.damage);
        buf.writeBoolean(msg.weak);
    }

    public static DamagePopupS2CPacket decode(FriendlyByteBuf buf) {
        return new DamagePopupS2CPacket(buf.readInt(), buf.readFloat(), buf.readBoolean());
    }

    public static void handle(DamagePopupS2CPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            if (Minecraft.getInstance().player != null) {
                String label = msg.weak
                        ? String.format("§e§lWEAK! §f%.1f DMG §b[1 MORE]", msg.damage)
                        : String.format("§bHIT: §f%.1f DMG", msg.damage);
                Minecraft.getInstance().player.displayClientMessage(Component.literal(label), true);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
