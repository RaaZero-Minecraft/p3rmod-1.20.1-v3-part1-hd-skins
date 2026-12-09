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

public class TartarusStairsBlock extends Block {
    public TartarusStairsBlock(Properties properties) { super(properties); }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer sp && TartarusManager.isInTartarus(level)) advance(sp);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (!level.isClientSide && entity instanceof ServerPlayer sp && TartarusManager.isInTartarus(level)
                && sp.tickCount % 20 == 0) advance(sp);
    }

    private void advance(ServerPlayer sp) {
        int remaining = TartarusManager.getRemainingPortalEnemies(sp);
        if (remaining > 0) {
            sp.displayClientMessage(net.minecraft.network.chat.Component.literal("§c転移門が封印されています。残り敵: " + remaining + "体"), true);
            TartarusManager.highlightRemainingEnemies(sp);
            return;
        }
        sp.getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(data -> {
            TartarusManager.goToFloor(sp, data.getCurrentTartarusFloor() + 1);
        });
    }
}
