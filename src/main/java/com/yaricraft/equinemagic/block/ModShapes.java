package com.yaricraft.equinemagic.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Outlines of the blocks that are not full cubes, matching their models. */
public final class ModShapes {
    public static final VoxelShape PEDESTAL = Shapes.or(Block.column(12, 0, 2), Block.column(6, 2, 12), Block.column(12, 12, 16));
    public static final VoxelShape BELL = Shapes.or(Block.column(10, 0, 2), Block.column(8, 2, 9), Block.column(6, 9, 11), Block.column(2, 11, 14));
    public static final VoxelShape STATUE = Shapes.or(Block.column(12, 0, 2), Block.column(8, 2, 16));
    /** The vanilla cauldron: a hollow tub on four legs. */
    public static final VoxelShape CAULDRON = Shapes.join(Shapes.block(),
            Shapes.or(Block.column(16, 8, 0, 3), Block.column(8, 16, 0, 3), Block.column(12, 0, 3), Block.column(12, 4, 16)),
            BooleanOp.ONLY_FIRST);

    private ModShapes() {}
}
