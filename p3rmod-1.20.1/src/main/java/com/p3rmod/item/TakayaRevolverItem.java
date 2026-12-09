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
 * Strega Exclusive Drop from Takaya.
 */
public class TakayaRevolverItem extends Item {
    public TakayaRevolverItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel sl) {
            player.getCooldowns().addCooldown(this, 16);
            sl.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.8f, 1.7f);

            Vec3 eye = player.getEyePosition();
            Vec3 look = player.getLookAngle();
            for (int i = 1; i <= 24; i++) {
                Vec3 pos = eye.add(look.scale(i));
                sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, pos.x, pos.y, pos.z, 2, 0.05, 0.05, 0.05, 0.01);
                AABB box = new AABB(pos.subtract(0.8, 0.8, 0.8), pos.add(0.8, 0.8, 0.8));
                List<LivingEntity> hits = sl.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive());
                if (!hits.isEmpty()) {
                    LivingEntity target = hits.get(0);
                    target.hurt(sl.damageSources().playerAttack(player), 22.0f);
                    target.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1));
                    break;
                }
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§5[ストレガ限定ドロップ] タカヤの大型リボルバー"));
        tooltip.add(Component.literal("§7右クリックで呪怨を帯びた霊撃弾を発射 (威力22)"));
    }
}
