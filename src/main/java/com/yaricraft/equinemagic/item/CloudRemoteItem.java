package com.yaricraft.equinemagic.item;

import com.yaricraft.equinemagic.enums.ESpectralChip;
import com.yaricraft.equinemagic.player.EquineMagicPlayer;
import com.yaricraft.equinemagic.registry.ModDataComponents;
import com.yaricraft.equinemagic.registry.ModItems;
import com.yaricraft.equinemagic.world.CloudProtection;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/**
 * Remembers the cloudavator its holder last rode. Using it within range, for {@link #MAGIC_COST}
 * magic, returns the holder to that cloud and forgets it.
 *
 * <p>Spectral chips upgrade a remote: pick a chip up in an inventory and right-click it onto the
 * remote. See {@link CloudRemoteUpgrades} for what each does.
 */
public class CloudRemoteItem extends Item {
    public static final int RANGE = 64;
    public static final int MAGIC_COST = 10;

    public CloudRemoteItem(Properties properties) {
        super(properties);
    }

    public static CloudRemoteUpgrades upgrades(ItemStack remote) {
        return remote.getOrDefault(ModDataComponents.REMOTE_UPGRADES, CloudRemoteUpgrades.NONE);
    }

    /** The remote's reach in blocks: {@link #RANGE}, doubled by each range chip. */
    public static int range(ItemStack remote) {
        return RANGE << upgrades(remote).range();
    }

    /** Whether {@code cloud} is within {@code range} of {@code player}, measured block by block along the axes. */
    public static boolean inRange(Player player, BlockPos cloud, int range) {
        return player.blockPosition().distManhattan(cloud) <= range;
    }

    /**
     * Fits {@code chip} to {@code remote}, using one up. Returns false, changing nothing, if the
     * item is not an upgrade chip or the remote cannot take another of it.
     */
    public static boolean applyUpgrade(ItemStack remote, ItemStack chip) {
        ESpectralChip kind = ModItems.chipOf(chip.getItem());
        if (kind == null) return false;
        CloudRemoteUpgrades upgraded = upgrades(remote).with(kind);
        if (upgraded == null) return false;
        remote.set(ModDataComponents.REMOTE_UPGRADES, upgraded);
        chip.shrink(1);
        return true;
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack self, ItemStack other, Slot slot, ClickAction action, Player player, SlotAccess carried) {
        if (action != ClickAction.SECONDARY || !slot.allowModification(player) || other.isEmpty()) return false;
        if (!applyUpgrade(self, other)) return false;
        // A dome chip fitted to a remote that already has a cloud protects that cloud at once.
        GlobalPos cloud = self.get(ModDataComponents.LAST_CLOUD);
        if (cloud != null) protect(player, self, cloud);
        player.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.8F, 1.2F);
        return true;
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
        if (target.isEmpty()) return;
        GlobalPos stored = GlobalPos.of(player.level().dimension(), cloud.immutable());
        GlobalPos previous = target.get(ModDataComponents.LAST_CLOUD);
        if (previous != null && !previous.equals(stored)) release(player, target, previous);
        target.set(ModDataComponents.LAST_CLOUD, stored);
        protect(player, target, stored);
    }

    /** Protects {@code cloud} for {@code player} if {@code remote} has a dome chip. Does nothing on a client. */
    private static void protect(Player player, ItemStack remote, GlobalPos cloud) {
        if (!upgrades(remote).protection() || player.level().getServer() == null) return;
        CloudProtection protection = CloudProtection.get(player.level().getServer(), cloud);
        if (protection != null) protection.protect(cloud.pos(), player.getUUID());
    }

    /** Ends the protection {@code remote} gave {@code cloud}, when the remote lets go of it. */
    private static void release(Player player, ItemStack remote, GlobalPos cloud) {
        if (!upgrades(remote).protection() || player.level().getServer() == null) return;
        CloudProtection protection = CloudProtection.get(player.level().getServer(), cloud);
        if (protection != null) protection.release(cloud.pos());
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        GlobalPos cloud = stack.get(ModDataComponents.LAST_CLOUD);
        if (cloud == null) return InteractionResult.PASS;
        if (!(player instanceof ServerPlayer serverPlayer) || !(level instanceof ServerLevel serverLevel)) return InteractionResult.SUCCESS;
        CloudRemoteUpgrades upgrades = upgrades(stack);
        ServerLevel target = serverLevel;
        if (cloud.dimension() != level.dimension()) {
            // Coordinates in another dimension say nothing about distance, so range does not apply.
            target = upgrades.dimensional() ? serverLevel.getServer().getLevel(cloud.dimension()) : null;
            if (target == null) {
                player.sendSystemMessage(Component.translatable("message.equinemagic.remote.other_dimension"));
                return InteractionResult.FAIL;
            }
        } else if (!inRange(player, cloud.pos(), range(stack))) {
            player.sendSystemMessage(Component.translatable("message.equinemagic.remote.out_of_range"));
            return InteractionResult.FAIL;
        }
        if (!EquineMagicPlayer.spendMagic(player, MAGIC_COST)) return InteractionResult.FAIL;
        BlockPos pos = cloud.pos();
        double offsetY = target.getBlockState(pos.above()).isAir() ? 0.0 : 0.5;
        serverPlayer.teleportTo(target, pos.getX() + 0.5, pos.getY() + 1.015625 + offsetY, pos.getZ() + 0.5, Set.of(),
                serverPlayer.getYRot(), serverPlayer.getXRot(), false);
        if (!upgrades.memory()) {
            release(player, stack, cloud);
            stack.remove(ModDataComponents.LAST_CLOUD);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        GlobalPos cloud = stack.get(ModDataComponents.LAST_CLOUD);
        if (cloud != null) {
            BlockPos pos = cloud.pos();
            tooltip.accept(Component.translatable("tooltip.equinemagic.last_cloud", pos.getX(), pos.getY(), pos.getZ()).withStyle(ChatFormatting.GRAY));
            tooltip.accept(Component.translatable("tooltip.equinemagic.last_cloud_dimension", cloud.dimension().identifier().toString()).withStyle(ChatFormatting.DARK_GRAY));
        }
        CloudRemoteUpgrades upgrades = upgrades(stack);
        if (upgrades.range() > 0) tooltip.accept(Component.translatable("tooltip.equinemagic.upgrade.range", range(stack)).withStyle(ChatFormatting.GOLD));
        if (upgrades.dimensional()) tooltip.accept(Component.translatable("tooltip.equinemagic.upgrade.dimensional").withStyle(ChatFormatting.GOLD));
        if (upgrades.memory()) tooltip.accept(Component.translatable("tooltip.equinemagic.upgrade.memory").withStyle(ChatFormatting.GOLD));
        if (upgrades.protection()) tooltip.accept(Component.translatable("tooltip.equinemagic.upgrade.protection").withStyle(ChatFormatting.GOLD));
    }
}
