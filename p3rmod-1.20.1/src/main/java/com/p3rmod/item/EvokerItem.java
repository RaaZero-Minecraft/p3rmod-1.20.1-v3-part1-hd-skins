package com.p3rmod.item;

import com.p3rmod.capability.PlayerPersonaProvider;
import com.p3rmod.client.renderer.EvokerRenderer;
import com.p3rmod.entity.ModEntities;
import com.p3rmod.entity.PersonaEntity;
import com.p3rmod.network.ModNetwork;
import com.p3rmod.network.SyncPersonaDataS2CPacket;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

public class EvokerItem extends Item implements GeoItem {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public EvokerItem(Properties properties) {
        super(properties);
    }

    /**
     * Returns true if the player currently carries an Evoker in main inventory, hotbar, or offhand.
     */
    public static boolean hasEvoker(Player player) {
        if (player == null) return false;
        if (player.getOffhandItem().is(ModItems.EVOKER.get())) return true;
        for (ItemStack stack : player.getInventory().items) {
            if (!stack.isEmpty() && stack.is(ModItems.EVOKER.get())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            togglePersonaSummon(serverPlayer);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    public static void togglePersonaSummon(ServerPlayer player) {
        if (!hasEvoker(player)) {
            player.displayClientMessage(Component.literal("§c[ロック中] 召喚器を所持していないためペルソナを召喚できません！"), true);
            return;
        }
        player.getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(data -> {
            ServerLevel sl = player.serverLevel();
            if (data.isSummoned()) {
                data.setSummoned(false);
                sl.playSound(null, player.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.8f, 1.4f);
                player.displayClientMessage(Component.literal("§b[ペルソナ帰還] §f" + data.getActivePersona().getSpecies().getJapaneseName()), true);
            } else {
                data.setSummoned(true);
                sl.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.65f, 1.8f);
                sl.playSound(null, player.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.9f, 1.3f);
                sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, player.getX(), player.getY() + 1.5, player.getZ(), 35, 0.6, 0.6, 0.6, 0.08);
                sl.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.6, player.getZ(), 20, 0.5, 0.5, 0.5, 0.1);

                PersonaEntity persona = ModEntities.PERSONA.get().create(sl);
                if (persona != null) {
                    persona.setOwner(player);
                    persona.setSpecies(data.getActivePersona().getSpecies());
                    persona.setPos(player.getX(), player.getY() + 1.4, player.getZ());
                    sl.addFreshEntity(persona);
                    data.setActivePersonaEntityId(persona.getId());
                }
                player.displayClientMessage(Component.literal("§b「ペルソナッ！」 §e" + data.getActivePersona().getSpecies().getJapaneseName()
                        + " §7(Lv." + data.getActivePersona().getLevel() + ")"), true);
            }
            ModNetwork.sendToPlayer(new SyncPersonaDataS2CPacket(data.saveNBT()), player);
        });
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§bS.E.E.S.制式 ペルソナ召喚器"));
        tooltip.add(Component.literal("§e※インベントリ所持中のみペルソナ召喚・切替が解放"));
        tooltip.add(Component.literal("§7右クリック / [G]キー: ペルソナ召喚・帰還"));
        tooltip.add(Component.literal("§7[R]キー: スキル発動 / [X]キー: スキル切替"));
        tooltip.add(Component.literal("§7[C]キー: ペルソナ切替 / [V]キー: テウルギア発動"));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private EvokerRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.renderer == null) {
                    this.renderer = new EvokerRenderer();
                }
                return this.renderer;
            }
        });
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 0, state ->
                state.setAndContinue(RawAnimation.begin().thenLoop("idle"))));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
