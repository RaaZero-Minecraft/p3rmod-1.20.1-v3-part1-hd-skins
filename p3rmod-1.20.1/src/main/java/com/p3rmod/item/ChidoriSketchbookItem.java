package com.p3rmod.item;

import com.p3rmod.capability.PlayerPersonaProvider;
import com.p3rmod.network.ModNetwork;
import com.p3rmod.network.SyncPersonaDataS2CPacket;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Strega Exclusive Drop from Chidori: Chidori's Sketchbook (チドリのスケッチブック).
 */
public class ChidoriSketchbookItem extends Item {
    public ChidoriSketchbookItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            player.getCooldowns().addCooldown(this, 100);
            sp.heal(14.0f);
            sp.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 300, 1));
            sp.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 400, 1));
            sp.getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(data -> {
                data.setCurrentSp(data.getCurrentSp() + 25);
                ModNetwork.sendToPlayer(new SyncPersonaDataS2CPacket(data.saveNBT()), sp);
            });
            if (level instanceof ServerLevel sl) {
                sl.playSound(null, sp.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.0f, 1.2f);
                sl.sendParticles(ParticleTypes.HEART, sp.getX(), sp.getY() + 1.2, sp.getZ(), 16, 0.7, 0.7, 0.7, 0.04);
                sl.sendParticles(ParticleTypes.CRIMSON_SPORE, sp.getX(), sp.getY() + 1.0, sp.getZ(), 25, 0.8, 0.8, 0.8, 0.05);
            }
            sp.displayClientMessage(Component.literal("§4[チドリのスケッチブック] §f生命力の共鳴によりHP・SP回復＆再生付与！"), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§4[ストレガ限定ドロップ] チドリのスケッチブック"));
        tooltip.add(Component.literal("§7右クリックで生命力を分け与えHP/SP回復＋再生・衝撃吸収付与"));
    }
}
