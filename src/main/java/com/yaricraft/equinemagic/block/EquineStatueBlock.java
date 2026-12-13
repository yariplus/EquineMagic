package com.yaricraft.equinemagic.block;

import com.yaricraft.equinemagic.player.EquineMagicPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Breaking an equine statue darkens whoever broke it. */
public class EquineStatueBlock extends ShapedBlock {
    public static final int DARKNESS_ON_BREAK = 50;

    public EquineStatueBlock(Properties properties) {
        super(properties, ModShapes.STATUE);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()) EquineMagicPlayer.addDarkness(player, DARKNESS_ON_BREAK);
        return super.playerWillDestroy(level, pos, state, player);
    }
}
