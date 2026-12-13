package com.yaricraft.equinemagic.item;

import com.yaricraft.equinemagic.entity.EquineAura;
import com.yaricraft.equinemagic.player.EquineMagicPlayer;
import com.yaricraft.equinemagic.registry.ModBlocks;
import com.yaricraft.equinemagic.registry.ModItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Alicorn dust. On a bookshelf it turns the shelf into research notes. On Silky TNT it sets off a
 * clearing: the land around is opened into a stepped dome and relaid as a meadow. Waved in the
 * air it commands nearby auras to fire at the block the player is looking at.
 */
public class AlicornDustItem extends Item {
    private static final int AURA_REACH = 30;
    private static final int MAGIC_PER_AURA = 5;
    /** Horizontal radius of the clearing at each height above the TNT, from its level upwards. */
    private static final int[] CLEARING_RADII = {4, 4, 4, 4, 4, 3, 2, 1};

    public AlicornDustItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState hit = level.getBlockState(pos);
        boolean bookshelf = hit.is(Blocks.BOOKSHELF);
        if (!bookshelf && !hit.is(ModBlocks.EQUINE_TNT.get())) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        ItemStack stack = context.getItemInHand();
        level.removeBlock(pos, false);
        if (bookshelf) {
            stack.shrink(1);
            Block.popResource(level, pos, new ItemStack(ModItems.BOOK_RESEARCH.get()));
        } else {
            if (level.getRandom().nextFloat() < 0.1F) {
                if (context.getPlayer() != null) context.getPlayer().sendSystemMessage(Component.translatable("message.equinemagic.alicorn.used_up"));
                stack.shrink(1);
            }
            makeClearing(level, pos);
        }
        return InteractionResult.SUCCESS;
    }

    private static boolean spared(Level level, BlockPos pos, BlockState state) {
        return state.isAir() || level.getBlockEntity(pos) != null || state.getDestroySpeed(level, pos) < 0;
    }

    private static void makeClearing(Level level, BlockPos center) {
        RandomSource random = level.getRandom();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dy = 0; dy < CLEARING_RADII.length; dy++) {
            int radius = CLEARING_RADII[dy];
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    pos.setWithOffset(center, dx, dy, dz);
                    BlockState state = level.getBlockState(pos);
                    if (spared(level, pos, state)) continue;
                    level.removeBlock(pos, false);
                    if (!(state.getBlock() instanceof LiquidBlock)) Block.popResource(level, pos, new ItemStack(state.getBlock()));
                }
            }
        }
        // Three layers of ground: grass with the odd pond or flower on top, dirt beneath.
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                for (int dy = -1; dy >= -3; dy--) {
                    pos.setWithOffset(center, dx, dy, dz);
                    BlockState state = level.getBlockState(pos);
                    if (spared(level, pos, state) || state.is(Blocks.DIRT) || state.is(Blocks.GRASS_BLOCK) || pos.getY() < level.getMinY() + 5) continue;
                    if (dy == -1) {
                        if (random.nextFloat() < 0.1F) {
                            level.setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
                        } else {
                            level.setBlockAndUpdate(pos, Blocks.GRASS_BLOCK.defaultBlockState());
                            if (random.nextFloat() < 0.1F) {
                                Block plant = switch (random.nextInt(3)) {
                                    case 0 -> Blocks.SHORT_GRASS;
                                    case 1 -> Blocks.POPPY;
                                    default -> Blocks.DANDELION;
                                };
                                level.setBlockAndUpdate(pos.above(), plant.defaultBlockState());
                            }
                        }
                    } else {
                        level.setBlockAndUpdate(pos, Blocks.DIRT.defaultBlockState());
                    }
                    if (!(state.getBlock() instanceof LiquidBlock)) Block.popResource(level, center, new ItemStack(state.getBlock()));
                }
            }
        }
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        Vec3 eye = player.getEyePosition();
        BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(player.getLookAngle().scale(AURA_REACH)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        if (hit.getType() != HitResult.Type.BLOCK) return InteractionResult.PASS;
        List<EquineAura> auras = level.getEntitiesOfClass(EquineAura.class, new AABB(player.blockPosition()).inflate(12, 6, 12));
        Vec3 target = Vec3.atCenterOf(hit.getBlockPos());
        for (EquineAura aura : auras) {
            if (!EquineMagicPlayer.spendMagic(player, MAGIC_PER_AURA)) break;
            aura.shoot(target);
        }
        return InteractionResult.SUCCESS;
    }
}
