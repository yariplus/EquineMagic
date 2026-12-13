package com.yaricraft.equinemagic.blockentity;

import com.yaricraft.equinemagic.enums.ESpectralChip;
import com.yaricraft.equinemagic.registry.ModFluids;
import com.yaricraft.equinemagic.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemUtil;

/**
 * A machine that, while it can see the sky and holds spectra slurry, digs through a volume of
 * blocks one {@link #shoot} at a time and pushes what it digs into a neighbouring inventory.
 *
 * <p>The volume is swept in layers. Each layer is cut to a pattern: rows of columns, each cell
 * naming the filler block left behind. A machine with several patterns alternates them by layer.
 * Up to three spectral chips change the patterns and fillers.
 */
public abstract class SpectralManipulatorBlockEntity extends SpectralBlockEntity {
    public static final int CHIP_SLOTS = 3;
    /** Ticks of charging before the machine starts, and the slurry it needs to charge at all. */
    public static final int CHARGE_NEEDED = 20;
    private static final int SHOTS_PER_TICK = 3;
    /** The machine stops digging while it holds this many undelivered stacks. */
    private static final int MAX_HELD_STACKS = 6;

    protected final List<List<List<Integer>>> patterns = new ArrayList<>();
    protected final List<BlockState> fillers = new ArrayList<>();
    private final List<ItemStack> heldItems = new ArrayList<>();
    private Direction connectedDirection = Direction.NORTH;

    protected int workColumn = -1;
    protected int workRow;
    protected int workPattern;
    protected int workLayer;
    protected int depth = 64;
    protected int chargeAmount;
    /** Offsets of the first cell of the first layer from the machine: height, width and depth. */
    protected int hOffset;
    protected int wOffset;
    protected int dOffset;

    protected SpectralManipulatorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, CHIP_SLOTS);
        rebuildPatterns();
    }

    /** Sets the offsets for a machine without chips. */
    protected abstract void resetOffsets();

    /** The block of the given cell of the given layer. */
    protected abstract BlockPos target(int layer, int row, int column);

    /** Rebuilds the patterns and fillers from the installed chips. */
    protected final void rebuildPatterns() {
        patterns.clear();
        fillers.clear();
        fillers.add(Blocks.AIR.defaultBlockState());
        List<List<Integer>> rows = new ArrayList<>();
        for (int r = 0; r < 3; r++) {
            List<Integer> columns = new ArrayList<>();
            for (int c = 0; c < 3; c++) columns.add(0);
            rows.add(columns);
        }
        patterns.add(rows);
        resetOffsets();
        for (ItemStack stack : items) {
            ESpectralChip chip = ModItems.chipOf(stack.getItem());
            if (chip != null) install(chip);
        }
    }

    /** Applies one chip's change to the patterns. Most chips do nothing to most machines. */
    protected void install(ESpectralChip chip) {}

    private boolean hasChip(ESpectralChip chip) {
        for (ItemStack stack : items) {
            if (ModItems.chipOf(stack.getItem()) == chip) return true;
        }
        return false;
    }

    @Override
    public InteractionResult use(Player player, InteractionHand hand, ItemStack held) {
        if (held.is(ModFluids.SPECTRA_SLURRY_BUCKET.get())) {
            if (spectra() + BUCKET <= TANK_CAPACITY) {
                setSpectra(spectra() + BUCKET);
                player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, new ItemStack(Items.BUCKET)));
                tell(player, "manipulator.placed_spectra");
            }
        } else if (ModItems.chipOf(held.getItem()) != null) {
            if (chargeAmount != 0) {
                tell(player, "manipulator.active_no_chip");
            } else {
                int socket = -1;
                for (int i = CHIP_SLOTS - 1; i >= 0; i--) {
                    if (items.get(i).isEmpty()) socket = i;
                }
                if (socket == -1) {
                    tell(player, "manipulator.no_sockets");
                } else {
                    items.set(socket, held.split(1));
                    rebuildPatterns();
                    resetWork();
                    tell(player, "manipulator.installed_chip");
                    markUpdated();
                }
            }
        } else {
            tellStatus(player);
        }
        return InteractionResult.SUCCESS;
    }

    private void tellStatus(Player player) {
        if (spectra() == 0) tell(player, "manipulator.no_spectra");
        else tell(player, "manipulator.spectra", spectra());
        tell(player, chargeAmount == CHARGE_NEEDED ? "manipulator.active" : "manipulator.needs");
        int chips = 0;
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) chips++;
        }
        if (chips > 0) tell(player, "manipulator.chips", chips);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SpectralManipulatorBlockEntity machine) {
        if (!level.canSeeSky(pos.above(5))) {
            machine.chargeAmount = 0;
            return;
        }
        if (machine.chargeAmount >= CHARGE_NEEDED && machine.spectra() >= 1) {
            if (!machine.heldItems.isEmpty()) machine.storeItems();
            if (machine.heldItems.size() < MAX_HELD_STACKS) {
                for (int i = 0; i < SHOTS_PER_TICK; i++) machine.shoot();
            }
            machine.setSpectra(machine.spectra() - 1);
        } else if (machine.spectra() >= BUCKET) {
            if (machine.chargeAmount < CHARGE_NEEDED) machine.chargeAmount++;
        } else if (machine.chargeAmount > 0) {
            machine.chargeAmount--;
        }
    }

    private void resetWork() {
        workPattern = 0;
        workRow = 0;
        workColumn = -1;
        workLayer = 0;
    }

    /** Advances to the next cell and digs it. After the last layer the machine discharges and starts over. */
    protected void shoot() {
        if (workColumn + 1 >= patterns.get(workPattern).get(workRow).size()) {
            workColumn = 0;
            if (workRow + 1 >= patterns.get(workPattern).size()) {
                workRow = 0;
                workPattern = (workPattern + 1) % patterns.size();
                if (workLayer + 1 >= depth) {
                    resetWork();
                    chargeAmount = 0;
                    return;
                }
                workLayer++;
            } else {
                workRow++;
            }
        } else {
            workColumn++;
        }
        mineBlock(target(workLayer, workRow, workColumn), fillers.get(patterns.get(workPattern).get(workRow).get(workColumn)));
    }

    /**
     * Replaces the block at {@code pos} with {@code filler} and keeps its drops. Air, unbreakable
     * blocks, blocks with a block entity and blocks that already are the filler are left alone.
     */
    protected void mineBlock(BlockPos pos, BlockState filler) {
        if (!(level instanceof ServerLevel serverLevel) || serverLevel.isOutsideBuildHeight(pos)) return;
        BlockState mined = serverLevel.getBlockState(pos);
        if (mined.isAir() || mined.getDestroySpeed(serverLevel, pos) < 0 || serverLevel.getBlockEntity(pos) != null) return;
        if (hasChip(ESpectralChip.FILL)) filler = Blocks.STONE.defaultBlockState();
        if (mined.is(filler.getBlock())) return;
        List<ItemStack> drops = mined.getBlock() instanceof LiquidBlock ? List.of() : Block.getDrops(mined, serverLevel, pos, null);
        serverLevel.setBlockAndUpdate(pos, filler);
        for (ItemStack drop : drops) {
            if (!drop.isEmpty()) heldItems.add(drop);
        }
        setChanged();
    }

    /** Pushes the oldest held stack into the connected inventory, or tries the next side if it won't go. */
    private void storeItems() {
        if (level == null) return;
        if (connectedDirection.getAxis().isVertical()) connectedDirection = Direction.NORTH;
        ResourceHandler<ItemResource> inventory = level.getCapability(Capabilities.Item.BLOCK, worldPosition.relative(connectedDirection), connectedDirection.getOpposite());
        ItemStack stack = heldItems.get(0);
        ItemStack left = inventory == null ? stack : ItemUtil.insertItemReturnRemaining(inventory, stack, false, null);
        if (left.getCount() == stack.getCount()) {
            connectedDirection = connectedDirection.getClockWise();
        } else if (left.isEmpty()) {
            heldItems.remove(0);
        } else {
            heldItems.set(0, left);
        }
        setChanged();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level != null) {
            for (ItemStack stack : heldItems) Block.popResource(level, pos, stack);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("charge", chargeAmount);
        output.putInt("work_pattern", workPattern);
        output.putInt("work_row", workRow);
        output.putInt("work_column", workColumn);
        output.putInt("work_layer", workLayer);
        output.putString("connected", connectedDirection.getSerializedName());
        output.store("held", ItemStack.CODEC.listOf(), heldItems);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        rebuildPatterns();
        chargeAmount = input.getIntOr("charge", 0);
        workLayer = Math.max(0, input.getIntOr("work_layer", 0));
        workPattern = Math.clamp(input.getIntOr("work_pattern", 0), 0, patterns.size() - 1);
        workRow = Math.clamp(input.getIntOr("work_row", 0), 0, patterns.get(workPattern).size() - 1);
        workColumn = Math.clamp(input.getIntOr("work_column", -1), -1, patterns.get(workPattern).get(workRow).size() - 1);
        Direction direction = Direction.byName(input.getStringOr("connected", "north"));
        connectedDirection = direction == null ? Direction.NORTH : direction;
        heldItems.clear();
        heldItems.addAll(input.read("held", ItemStack.CODEC.listOf()).orElse(List.of()));
    }
}
