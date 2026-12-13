package com.yaricraft.equinemagic.blockentity;

import com.yaricraft.equinemagic.block.SpectralCannonBlock;
import com.yaricraft.equinemagic.enums.ESpectralChip;
import com.yaricraft.equinemagic.registry.ModBlockEntities;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Bores a 3 wide, 3 tall tunnel in the direction it faces. */
public class SpectralCannonBlockEntity extends SpectralManipulatorBlockEntity {
    public SpectralCannonBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SPECTRAL_CANNON.get(), pos, state);
    }

    @Override
    protected void resetOffsets() {
        hOffset = 0;
        wOffset = -1;
        dOffset = 1;
    }

    @Override
    protected BlockPos target(int layer, int row, int column) {
        Direction facing = getBlockState().getValue(SpectralCannonBlock.FACING);
        return worldPosition.relative(facing, dOffset + layer).relative(facing.getClockWise(), wOffset + column).above(hOffset + row);
    }

    /**
     * The plane chip widens the tunnel to five and lays a floor one block below the cannon:
     * a checkerboard of stone and smooth stone, kept up by alternating two patterns layer by layer.
     */
    @Override
    protected void install(ESpectralChip chip) {
        if (chip != ESpectralChip.PLANE) return;
        fillers.add(Blocks.SMOOTH_STONE.defaultBlockState());
        fillers.add(Blocks.STONE.defaultBlockState());
        hOffset = -1;
        wOffset--;
        int rowCount = patterns.get(0).size();
        int columnCount = patterns.get(0).get(0).size();
        List<List<Integer>> newRows = new ArrayList<>();
        for (int r = 0; r < rowCount; r++) {
            List<Integer> newColumns = new ArrayList<>();
            for (int c = 0; c < columnCount; c++) newColumns.add(0);
            newRows.add(newColumns);
        }
        patterns.add(newRows);
        int filler = 0;
        for (List<List<Integer>> rows : patterns) {
            rows.get(0).add(0);
            rows.get(0).add(0);
            for (int column = 0; column < columnCount + 2; column++) {
                rows.get(0).set(column, fillers.size() - 1 + filler);
                filler = filler == 0 ? -1 : 0;
            }
            for (int row = 1; row < rowCount; row++) {
                rows.get(row).add(0, rows.get(row).get(0));
                rows.get(row).add(rows.get(row).get(rows.get(row).size() - 1));
            }
        }
    }
}
