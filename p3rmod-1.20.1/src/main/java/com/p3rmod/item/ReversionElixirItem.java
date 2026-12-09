package com.p3rmod.item;

import com.p3rmod.capability.PlayerPersonaProvider;
import com.p3rmod.network.ModNetwork;
import com.p3rmod.network.SyncPersonaDataS2CPacket;
import net.minecraft.network.chat.Component;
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
 * Strega Exclusive Drop: Persona Suppression / Reversion Drug (逆行の薬).
 */
public class ReversionElixirItem extends Item {
    public ReversionElixirItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            sp.heal(sp.getMaxHealth());
            sp.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 600, 1));
            sp.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 1));
            sp.getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(data -> {
                data.setCurrentSp(data.getMaxSp());
                data.addTheurgy(50);
                ModNetwork.sendToPlayer(new SyncPersonaDataS2CPacket(data.saveNBT()), sp);
            });
            sp.level().playSound(null, sp.blockPosition(), SoundEvents.HONEY_DRINK, SoundSource.PLAYERS, 1.0f, 1.2f);
            sp.displayClientMessage(Component.literal("§d[逆行の薬] HP・SP全回復＆テウルギアゲージ+50%！"), true);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§d[ストレガ限定ドロップ] 逆行の薬"));
        tooltip.add(Component.literal("§7使用でHP/SP全回復・テウルギア+50%・一時強化"));
    }
}
