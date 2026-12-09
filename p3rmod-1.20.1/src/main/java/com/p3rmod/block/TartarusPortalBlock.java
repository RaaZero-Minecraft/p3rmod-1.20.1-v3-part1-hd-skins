package com.p3rmod.block;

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

public class TartarusPortalBlock extends Block {
    public TartarusPortalBlock(Properties properties) { super(properties); }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos,
                                 Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide || !(player instanceof ServerPlayer sp)) {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        int remaining = TartarusManager.getRemainingPortalEnemies(sp);
        if (remaining > 0) {
            sp.displayClientMessage(Component.literal("§c転移門が封印されています。残り敵: " + remaining + "体"), true);
            TartarusManager.highlightRemainingEnemies(sp);
            return InteractionResult.CONSUME;
        }

        sp.getCapability(com.p3rmod.capability.PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(data -> {
            int next = Math.min(263, data.getCurrentTartarusFloor() + 1);
            TartarusManager.goToFloor(sp, next);
        });
        return InteractionResult.CONSUME;
    }
}
