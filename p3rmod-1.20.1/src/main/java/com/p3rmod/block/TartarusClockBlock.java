package com.p3rmod.block;

import com.p3rmod.capability.PlayerPersonaProvider;
import com.p3rmod.network.ModNetwork;
import com.p3rmod.network.SyncPersonaDataS2CPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Tartarus Checkpoint Save Clock (セーブ時計).
 * Placed every 10 floors (10F-90F). Saves progress so the next Dark Hour starts from this floor!
 */
public class TartarusClockBlock extends Block {
    public TartarusClockBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            sp.getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(data -> {
                int floor = data.getCurrentTartarusFloor();
                data.setSavedTartarusFloor(floor);
                data.setCurrentSp(data.getMaxSp());
                sp.heal(sp.getMaxHealth());

                if (level instanceof ServerLevel sl) {
                    sl.playSound(null, pos, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 1.0f, 1.2f);
                    sl.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 30, 0.5, 0.6, 0.5, 0.06);
                }
                sp.sendSystemMessage(Component.literal("§b§l[セーブ完了] §fタルタロス §e第" + floor + "層 §fを記録し、HP・SPを全回復しました！次回の影時間からこの階層で再開できます。"));
                ModNetwork.sendToPlayer(new SyncPersonaDataS2CPacket(data.saveNBT()), sp);
            });
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
