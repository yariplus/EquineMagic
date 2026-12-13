package com.yaricraft.equinemagic.item;

import com.yaricraft.equinemagic.player.EquineMagicPlayer;
import com.yaricraft.equinemagic.registry.ModDataComponents;
import com.yaricraft.equinemagic.registry.ModItems;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/**
 * Remembers the cloudavator its holder last rode. Using it within range, for {@link #MAGIC_COST}
 * magic, returns the holder to that cloud and forgets it.
 */
public class CloudRemoteItem extends Item {
    public static final int RANGE = 64;
    public static final int MAGIC_COST = 10;

    public CloudRemoteItem(Properties properties) {
        super(properties);
    }

    /** Whether {@code cloud} is within the remote's reach of {@code player}, measured block by block along the axes. */
    public static boolean inRange(Player player, BlockPos cloud) {
        return player.blockPosition().distManhattan(cloud) <= RANGE;
    }

    /**
     * Records {@code cloud} on one of the player's remotes: the one in hand, else the first one
     * that remembers nothing, else the first one found.
     */
    public static void storeCloud(Player player, BlockPos cloud) {
        ItemStack target = ItemStack.EMPTY;
        if (player.getMainHandItem().is(ModItems.CLOUD_REMOTE.get())) {
            target = player.getMainHandItem();
        } else {
            Inventory inventory = player.getInventory();
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                ItemStack stack = inventory.getItem(i);
                if (!stack.is(ModItems.CLOUD_REMOTE.get())) continue;
                if (!stack.has(ModDataComponents.LAST_CLOUD)) {
                    target = stack;
                    break;
                }
                if (target.isEmpty()) target = stack;
            }
        }
        if (!target.isEmpty()) target.set(ModDataComponents.LAST_CLOUD, cloud.immutable());
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockPos cloud = stack.get(ModDataComponents.LAST_CLOUD);
        if (cloud == null) return InteractionResult.PASS;
        if (!(player instanceof ServerPlayer serverPlayer) || !(level instanceof ServerLevel serverLevel)) return InteractionResult.SUCCESS;
        if (!inRange(player, cloud) || !EquineMagicPlayer.spendMagic(player, MAGIC_COST)) return InteractionResult.FAIL;
        double offsetY = level.getBlockState(cloud.above()).isAir() ? 0.0 : 0.5;
        serverPlayer.teleportTo(cloud.getX() + 0.5, cloud.getY() + 1.015625 + offsetY, cloud.getZ() + 0.5);
        stack.remove(ModDataComponents.LAST_CLOUD);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        BlockPos cloud = stack.get(ModDataComponents.LAST_CLOUD);
        if (cloud != null) {
            tooltip.accept(Component.translatable("tooltip.equinemagic.last_cloud", cloud.getX(), cloud.getY(), cloud.getZ()).withStyle(ChatFormatting.GRAY));
        }
    }
}
