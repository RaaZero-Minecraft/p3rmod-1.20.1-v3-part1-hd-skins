package com.p3rmod.block;

import com.p3rmod.capability.PlayerPersonaProvider;
import com.p3rmod.world.TartarusManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Tartarus Ascension Portal/Stairs (上層への階段).
 * Right-clicking or stepping onto it advances to the next floor (1F -> 100F).
 */
public class TartarusStairsBlock extends Block {
    public TartarusStairsBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer sp && TartarusManager.isInTartarus(level)) {
            advance(sp);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (!level.isClientSide && entity instanceof ServerPlayer sp && TartarusManager.isInTartarus(level)) {
            if (sp.tickCount % 20 == 0) {
                advance(sp);
            }
        }
    }

    private void advance(ServerPlayer sp) {
        sp.getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(data -> {
            int nextFloor = Math.min(100, data.getCurrentTartarusFloor() + 1);
            TartarusManager.goToFloor(sp, nextFloor);
        });
    }
}
