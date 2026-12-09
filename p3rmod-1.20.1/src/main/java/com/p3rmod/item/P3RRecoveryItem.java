package com.p3rmod.item;

import com.p3rmod.capability.PlayerPersonaProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/** Consumable recovery supplies; values are Minecraft health points and Persona SP. */
public class P3RRecoveryItem extends Item {
    private final int health;
    private final int sp;
    private final boolean fullHealth;
    private final boolean fullSp;
    private final boolean partyHeal;

    public P3RRecoveryItem(int health, int sp, boolean fullHealth, boolean fullSp, boolean partyHeal, Properties properties) {
        super(properties);
        this.health = health;
        this.sp = sp;
        this.fullHealth = fullHealth;
        this.fullSp = fullSp;
        this.partyHeal = partyHeal;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        int healed = 0;
        if (partyHeal) {
            for (Player nearby : level.getEntitiesOfClass(Player.class, player.getBoundingBox().inflate(8.0), Player::isAlive)) {
                float before = nearby.getHealth();
                nearby.heal(fullHealth ? nearby.getMaxHealth() : health);
                healed += Math.round(nearby.getHealth() - before);
            }
        } else {
            float before = player.getHealth();
            player.heal(fullHealth ? player.getMaxHealth() : health);
            healed = Math.round(player.getHealth() - before);
        }

        final int healAmount = healed;
        serverPlayer.getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(data -> {
            data.setCurrentSp(fullSp ? data.getMaxSp() : data.getCurrentSp() + sp);
            serverPlayer.sendSystemMessage(Component.literal("§a[回復] HP +" + healAmount + " / SP +" + (fullSp ? "MAX" : sp)));
        });
        level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.8f, 1.0f);
        if (!player.getAbilities().instabuild) stack.shrink(1);
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        String hp = fullHealth ? "HP全回復" : (health > 0 ? "HP +" + health : "HP回復なし");
        String spText = fullSp ? "SP全回復" : (sp > 0 ? "SP +" + sp : "SP回復なし");
        tooltip.add(Component.literal("§7" + hp + " / " + spText + (partyHeal ? "（周囲8ブロック）" : "")));
    }
}
