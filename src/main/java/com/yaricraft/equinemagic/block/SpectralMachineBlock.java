package com.yaricraft.equinemagic.block;

import com.yaricraft.equinemagic.blockentity.SpectralBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** A block whose block entity is worked by hand: every use is passed to {@link SpectralBlockEntity#use}. */
public abstract class SpectralMachineBlock extends BaseEntityBlock {
    protected SpectralMachineBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        return level.getBlockEntity(pos) instanceof SpectralBlockEntity machine ? machine.use(player, hand, stack) : InteractionResult.PASS;
    }
}
