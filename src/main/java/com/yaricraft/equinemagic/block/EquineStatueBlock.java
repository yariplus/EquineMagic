package com.yaricraft.equinemagic.block;

import com.yaricraft.equinemagic.enums.EEquineFoci;
import com.yaricraft.equinemagic.player.EquineMagicPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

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

    /** Using the statue moves the player's focus on to the next selectable one. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        EquineMagicPlayer data = EquineMagicPlayer.get(player);
        EEquineFoci focus = data.focus().nextSelectable();
        data.withFocus(focus).set(player);
        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 1.0F);
        player.sendSystemMessage(Component.translatable("message.equinemagic.focus.changed", focus.displayName()));
        return InteractionResult.SUCCESS;
    }
}
