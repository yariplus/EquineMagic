package com.yaricraft.equinemagic.gametest;

import java.util.List;

import com.yaricraft.equinemagic.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Tests that the blocks with their own shaped models do not behave like solid cubes for light. */
public final class ShapedBlockTests {
    private ShapedBlockTests() {}

    public static void init() {
        EquineMagicTests.add("shaped_blocks_are_not_solid", 20, ShapedBlockTests::shapedBlocksAreNotSolid);
        EquineMagicTests.add("shaped_blocks_pass_light", 40, ShapedBlockTests::shapedBlocksPassLight);
    }

    private static List<Block> shaped() {
        return List.of(ModBlocks.EQUINE_BELL.get(), ModBlocks.EQUINE_STATUE.get(), ModBlocks.SPECTRAL_CAULDRON.get(), ModBlocks.PEDESTAL.get());
    }

    /** None of them hides its neighbours' faces, blocks sky light, or has a full-cube outline. */
    private static void shapedBlocksAreNotSolid(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(3, 1, 3));
        for (Block block : shaped()) {
            BlockState state = block.defaultBlockState();
            String name = block.getDescriptionId();
            helper.assertTrue(!state.canOcclude(), name + " should not occlude its neighbours");
            helper.assertTrue(state.propagatesSkylightDown(), name + " should let sky light through");
            helper.assertTrue(!Block.isShapeFullBlock(state.getShape(helper.getLevel(), pos)), name + " should not have a full-cube outline");
            helper.assertTrue(!state.isSolidRender(), name + " should not render as a solid cube");
        }
        helper.succeed();
    }

    /**
     * Light from a lamp reaches the far side of each block: a row of the four blocks sits between
     * glowstone and a sealed stone tunnel, and the tunnel's far end must be lit.
     */
    private static void shapedBlocksPassLight(GameTestHelper helper) {
        // A sealed 1x1 tunnel along x at y=2, z=3: glowstone at x=0, the four blocks at x=1..4, air at x=5.
        for (int x = 0; x <= 6; x++) {
            for (int y = 1; y <= 3; y++) {
                for (int z = 2; z <= 4; z++) helper.setBlock(x, y, z, Blocks.STONE);
            }
        }
        helper.setBlock(0, 2, 3, Blocks.GLOWSTONE);
        List<Block> blocks = shaped();
        for (int i = 0; i < blocks.size(); i++) helper.setBlock(1 + i, 2, 3, blocks.get(i));
        BlockPos end = new BlockPos(5, 2, 3);
        helper.setBlock(end, Blocks.AIR);
        helper.succeedWhen(() -> {
            int light = helper.getLevel().getBrightness(LightLayer.BLOCK, helper.absolutePos(end));
            // Glowstone is 15 and each block along the way costs one level.
            helper.assertValueEqual(light, 15 - 5, "block light past the four blocks");
        });
    }
}
