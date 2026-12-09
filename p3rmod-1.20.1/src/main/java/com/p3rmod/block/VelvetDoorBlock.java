package com.p3rmod.block;

import com.p3rmod.item.EvokerItem;
import com.p3rmod.world.TartarusManager;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Velvet Room Door (ベルベットルームの扉).
 * Appears at 00:00 (midnight) when holding an Evoker; right-clicking warps into Tartarus!
 */
public class VelvetDoorBlock extends Block {
    public VelvetDoorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            if (!EvokerItem.hasEvoker(sp)) {
                sp.displayClientMessage(Component.literal("§c[扉は閉ざされている] 召喚器を所持していないためタルタロスへ入れません。"), true);
                return InteractionResult.CONSUME;
            }
            if (TartarusManager.isInTartarus(level)) {
                TartarusManager.exitTartarus(sp);
            } else {
                TartarusManager.enterTartarus(sp);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
