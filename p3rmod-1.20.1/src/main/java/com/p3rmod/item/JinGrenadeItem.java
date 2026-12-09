package com.p3rmod.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Strega Exclusive Drop from Jin.
 */
public class JinGrenadeItem extends Item {
    public JinGrenadeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel sl) {
            player.getCooldowns().addCooldown(this, 20);
            Vec3 impact = player.position().add(player.getLookAngle().scale(8.0));
            sl.playSound(null, impact.x, impact.y, impact.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.1f, 1.0f);
            sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, impact.x, impact.y + 0.5, impact.z, 2, 0.5, 0.5, 0.5, 0.0);
            sl.sendParticles(ParticleTypes.FLAME, impact.x, impact.y + 0.5, impact.z, 45, 2.5, 1.0, 2.5, 0.08);

            AABB box = new AABB(impact.subtract(4.5, 3.0, 4.5), impact.add(4.5, 3.0, 4.5));
            for (LivingEntity target : sl.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive())) {
                target.hurt(sl.damageSources().playerAttack(player), 20.0f);
                target.setSecondsOnFire(6);
                target.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1));
            }
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§c[ストレガ限定ドロップ] ジンの特殊焼夷手榴弾"));
        tooltip.add(Component.literal("§7前方着弾点に広範囲の炎上・毒・虚弱爆破を引き起こす"));
    }
}
