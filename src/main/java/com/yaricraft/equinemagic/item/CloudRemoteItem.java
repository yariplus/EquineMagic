package com.yaricraft.equinemagic.item;

import com.yaricraft.equinemagic.enums.ESpectralChip;
import com.yaricraft.equinemagic.player.EquineMagicPlayer;
import com.yaricraft.equinemagic.registry.ModBlocks;
import com.yaricraft.equinemagic.registry.ModDataComponents;
import com.yaricraft.equinemagic.registry.ModItems;
import com.yaricraft.equinemagic.world.CloudAnchors;
import com.yaricraft.equinemagic.world.CloudProtection;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Remembers the cloudavator its holder last rode. Using it within range, for {@link #MAGIC_COST}
 * magic, returns the holder to that cloud and forgets it.
 *
 * <p>Spectral chips upgrade a remote: pick a chip up in an inventory and right-click it onto the
 * remote. See {@link CloudRemoteUpgrades} for what each does. With a helix chip, sneak-using the
 * remote on a creature or on one of this mod's blocks makes the remote follow it instead of a
 * fixed cloud. With a plane chip, sneak-using it places a cloudavator from the holder's
 * inventory where they are looking.
 */
public class CloudRemoteItem extends Item {
    public static final int RANGE = 64;
    public static final int MAGIC_COST = 10;
    /** The launcher reaches as far as the remote's range, but never further than this. */
    public static final int MAX_LAUNCH_REACH = 128;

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
        if (!target.isEmpty()) connect(player, target, GlobalPos.of(player.level().dimension(), cloud.immutable()));
    }

    /** Points {@code remote} at the fixed cloud {@code cloud}, letting go of whatever it held or followed. */
    private static void connect(Player player, ItemStack remote, GlobalPos cloud) {
        GlobalPos previous = remote.get(ModDataComponents.LAST_CLOUD);
        if (previous != null && !previous.equals(cloud)) release(player, remote, previous);
        remote.remove(ModDataComponents.FOLLOWING);
        remote.set(ModDataComponents.LAST_CLOUD, cloud);
        protect(player, remote, cloud);
    }

    /** Whether a remote can follow {@code block}: only blocks whose item keeps the anchor id while carried. */
    public static boolean canFollow(Block block) {
        return block.asItem() instanceof AnchoredBlockItem;
    }

    /**
     * Makes {@code remote} follow {@code entity}. Needs a helix chip. Returns whether it attached.
     */
    public static boolean followEntity(Player player, ItemStack remote, Entity entity) {
        if (!upgrades(remote).following() || player.level().getServer() == null) return false;
        follow(player, remote, new CloudRemoteTarget(entity.getUUID(), true), entityCloud(entity));
        return true;
    }

    /**
     * Makes {@code remote} follow the block at {@code pos}, wherever it is later carried and put
     * down. Needs a helix chip and a block that {@link #canFollow can be followed}. Returns
     * whether it attached.
     */
    public static boolean followBlock(Player player, ItemStack remote, BlockPos pos) {
        MinecraftServer server = player.level().getServer();
        if (!upgrades(remote).following() || server == null || !canFollow(player.level().getBlockState(pos).getBlock())) return false;
        GlobalPos where = GlobalPos.of(player.level().dimension(), pos.immutable());
        follow(player, remote, new CloudRemoteTarget(CloudAnchors.get(server).anchor(where), false), where);
        return true;
    }

    private static void follow(Player player, ItemStack remote, CloudRemoteTarget target, GlobalPos where) {
        GlobalPos previous = remote.get(ModDataComponents.LAST_CLOUD);
        if (previous != null) release(player, remote, previous);
        remote.set(ModDataComponents.FOLLOWING, target);
        remote.set(ModDataComponents.LAST_CLOUD, where);
        player.sendSystemMessage(Component.translatable("message.equinemagic.remote.following"));
    }

    /** The spot a remote following {@code entity} returns to: the block under its feet. */
    private static GlobalPos entityCloud(Entity entity) {
        return GlobalPos.of(entity.level().dimension(), entity.blockPosition().below());
    }

    /** Where {@code target} is now, or null if it cannot be found: an entity that is not loaded, or a block that is being carried or is gone. */
    private static @Nullable GlobalPos locate(MinecraftServer server, CloudRemoteTarget target) {
        if (!target.entity()) return CloudAnchors.get(server).find(server, target.id());
        for (ServerLevel level : server.getAllLevels()) {
            Entity entity = level.getEntity(target.id());
            if (entity != null && entity.isAlive()) return entityCloud(entity);
        }
        return null;
    }

    /**
     * Places a cloudavator from the player's inventory against the face {@code hit} and connects
     * {@code remote} to it. Needs a plane chip. Returns whether one was placed.
     */
    public static boolean launch(Player player, ItemStack remote, BlockHitResult hit) {
        if (!upgrades(remote).launcher() || !(player.level() instanceof ServerLevel level) || hit.getType() != HitResult.Type.BLOCK) return false;
        BlockPos pos = hit.getBlockPos().relative(hit.getDirection());
        if (!inRange(player, pos, launchReach(remote)) || !level.getBlockState(pos).canBeReplaced() || !level.mayInteract(player, pos)) {
            player.sendSystemMessage(Component.translatable("message.equinemagic.remote.launch_blocked"));
            return false;
        }
        Inventory inventory = player.getInventory();
        int slot = -1;
        for (int i = 0; i < inventory.getContainerSize() && slot < 0; i++) {
            if (inventory.getItem(i).is(ModBlocks.CLOUDAVATOR.asItem())) slot = i;
        }
        if (slot < 0) {
            player.sendSystemMessage(Component.translatable("message.equinemagic.remote.launch_needs_cloud"));
            return false;
        }
        level.setBlockAndUpdate(pos, ModBlocks.CLOUDAVATOR.get().defaultBlockState());
        if (!player.hasInfiniteMaterials()) inventory.getItem(slot).shrink(1);
        level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
        connect(player, remote, GlobalPos.of(level.dimension(), pos));
        return true;
    }

    public static int launchReach(ItemStack remote) {
        return Math.min(range(remote), MAX_LAUNCH_REACH);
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
        CloudRemoteUpgrades upgrades = upgrades(stack);
        if (player.isShiftKeyDown() && upgrades.launcher()) {
            if (level.isClientSide()) return InteractionResult.SUCCESS;
            Vec3 eye = player.getEyePosition();
            BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(player.getLookAngle().scale(launchReach(stack))),
                    ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
            return launch(player, stack, hit) ? InteractionResult.SUCCESS : InteractionResult.FAIL;
        }
        if (cloud == null) return InteractionResult.PASS;
        if (!(player instanceof ServerPlayer serverPlayer) || !(level instanceof ServerLevel serverLevel)) return InteractionResult.SUCCESS;
        CloudRemoteTarget following = stack.get(ModDataComponents.FOLLOWING);
        if (following != null) {
            cloud = locate(serverLevel.getServer(), following);
            if (cloud == null) {
                player.sendSystemMessage(Component.translatable("message.equinemagic.remote.target_lost"));
                return InteractionResult.FAIL;
            }
            stack.set(ModDataComponents.LAST_CLOUD, cloud);
        }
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
            stack.remove(ModDataComponents.FOLLOWING);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isShiftKeyDown()) return InteractionResult.PASS;
        ItemStack stack = context.getItemInHand();
        CloudRemoteUpgrades upgrades = upgrades(stack);
        boolean follows = upgrades.following() && canFollow(context.getLevel().getBlockState(context.getClickedPos()).getBlock());
        if (!follows && !upgrades.launcher()) return InteractionResult.PASS;
        if (context.getLevel().isClientSide()) return InteractionResult.SUCCESS;
        if (follows) return followBlock(player, stack, context.getClickedPos()) ? InteractionResult.SUCCESS : InteractionResult.FAIL;
        BlockHitResult hit = new BlockHitResult(context.getClickLocation(), context.getClickedFace(), context.getClickedPos(), false);
        return launch(player, stack, hit) ? InteractionResult.SUCCESS : InteractionResult.FAIL;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        // In creative mode the stack passed in is a copy, so work on the one in hand.
        ItemStack remote = player.getItemInHand(hand);
        if (!player.isShiftKeyDown() || !upgrades(remote).following()) return InteractionResult.PASS;
        if (player.level().isClientSide()) return InteractionResult.SUCCESS;
        return followEntity(player, remote, target) ? InteractionResult.SUCCESS : InteractionResult.FAIL;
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
        if (stack.has(ModDataComponents.FOLLOWING)) tooltip.accept(Component.translatable("tooltip.equinemagic.following").withStyle(ChatFormatting.AQUA));
        if (upgrades.following()) tooltip.accept(Component.translatable("tooltip.equinemagic.upgrade.following").withStyle(ChatFormatting.GOLD));
        if (upgrades.launcher()) tooltip.accept(Component.translatable("tooltip.equinemagic.upgrade.launcher").withStyle(ChatFormatting.GOLD));
        if (upgrades.protection()) tooltip.accept(Component.translatable("tooltip.equinemagic.upgrade.protection").withStyle(ChatFormatting.GOLD));
    }
}
