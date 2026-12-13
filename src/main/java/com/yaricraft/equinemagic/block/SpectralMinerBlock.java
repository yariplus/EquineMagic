package com.yaricraft.equinemagic.block;

import com.yaricraft.equinemagic.blockentity.SpectralMinerBlockEntity;
import com.yaricraft.equinemagic.blockentity.SpectralManipulatorBlockEntity;
import com.yaricraft.equinemagic.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class SpectralMinerBlock extends SpectralMachineBlock {
    public SpectralMinerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SpectralMinerBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.SPECTRAL_MINER.get(), SpectralManipulatorBlockEntity::serverTick);
    }
}
