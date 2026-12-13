package com.yaricraft.equinemagic.blockentity;

import com.yaricraft.equinemagic.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** Digs a 3x3 shaft straight down, starting two blocks beneath itself. */
public class SpectralMinerBlockEntity extends SpectralManipulatorBlockEntity {
    public SpectralMinerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SPECTRAL_MINER.get(), pos, state);
    }

    @Override
    protected void resetOffsets() {
        hOffset = -1;
        wOffset = -1;
        dOffset = -2;
    }

    @Override
    protected BlockPos target(int layer, int row, int column) {
        return worldPosition.offset(wOffset + column, dOffset - layer, hOffset + row);
    }
}
