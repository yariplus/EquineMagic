package com.yaricraft.equinemagic.block;

import com.yaricraft.equinemagic.enums.EElementalShard;
import com.yaricraft.equinemagic.enums.EEquineGem;
import com.yaricraft.equinemagic.player.EquineMagicPlayer;
import com.yaricraft.equinemagic.registry.ModItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Equine Bell of Fate. Ringing it strikes one random living thing nearby and darkens the
 * ringer. A zombie or skeleton killed by the toll leaves gems or elemental shards under the bell.
 */
public class BellOfFateBlock extends ShapedBlock {
    private static final EElementalShard[] ZOMBIE_SHARDS = {EElementalShard.BLUE, EElementalShard.RED, EElementalShard.PINK,
            EElementalShard.VIOLET, EElementalShard.ORANGE, EElementalShard.GREEN};
    public static final int DARKNESS_PER_RING = 50;
    /** A player this dark is hurt by the bell like a monster. */
    public static final int FATED_DARKNESS = 250;

    public BellOfFateBlock(Properties properties) {
        super(properties, ModShapes.BELL);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level instanceof ServerLevel serverLevel)) return InteractionResult.SUCCESS;
        level.playSound(null, pos, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 2.0F, 0.6F);
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(8, 4, 8));
        if (!entities.isEmpty()) {
            RandomSource random = level.getRandom();
            LivingEntity fated = entities.get(random.nextInt(entities.size()));
            if (fated.getType() == EntityTypes.ZOMBIE) {
                fated.hurtServer(serverLevel, level.damageSources().playerAttack(player), 10);
                if (fated.isDeadOrDying()) {
                    int roll = random.nextInt(9);
                    // A roll of 0 is the jackpot: one of every shard, and both gem prizes too.
                    if (roll == 0) {
                        for (EElementalShard shard : ZOMBIE_SHARDS) drop(level, pos, new ItemStack(ModItems.SHARDS.get(shard).get()));
                    }
                    if (roll <= 1) drop(level, pos, new ItemStack(ModItems.GEMS.get(EEquineGem.BLACK_OPAL).get(), 1 + random.nextInt(4)));
                    if (roll <= 2) drop(level, pos, new ItemStack(ModItems.GEMS.get(EEquineGem.CHROMA).get(), 1 + random.nextInt(2)));
                    else drop(level, pos, new ItemStack(ModItems.SHARDS.get(ZOMBIE_SHARDS[roll - 3]).get()));
                }
            } else if (fated.getType() == EntityTypes.SKELETON) {
                fated.hurtServer(serverLevel, level.damageSources().playerAttack(player), 10);
                if (fated.isDeadOrDying()) {
                    EEquineGem gem = random.nextInt(3) == 2 ? EEquineGem.CHROMA : EEquineGem.OPAL;
                    drop(level, pos, new ItemStack(ModItems.GEMS.get(gem).get(), 1 + random.nextInt(2)));
                }
            } else if (fated instanceof Player other && EquineMagicPlayer.get(other).darkness() >= FATED_DARKNESS) {
                fated.hurtServer(serverLevel, level.damageSources().playerAttack(player), 5);
            }
        }
        EquineMagicPlayer.addDarkness(player, DARKNESS_PER_RING);
        return InteractionResult.SUCCESS;
    }

    private static void drop(Level level, BlockPos pos, ItemStack stack) {
        level.addFreshEntity(new ItemEntity(level, pos.getX() + 0.5, pos.getY() - 0.5, pos.getZ() + 0.5, stack));
    }
}
