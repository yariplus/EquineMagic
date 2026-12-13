package com.yaricraft.equinemagic.blockentity;

import com.yaricraft.equinemagic.registry.ModDataComponents;
import com.yaricraft.equinemagic.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;

/** A machine with a spectra slurry tank and a few item slots, used by hand rather than through a menu. */
public abstract class SpectralBlockEntity extends BlockEntity {
    public static final int TANK_CAPACITY = 4000;
    public static final int BUCKET = 1000;

    private final FluidStacksResourceHandler tank = new FluidStacksResourceHandler(1, TANK_CAPACITY) {
        @Override
        public boolean isValid(int index, FluidResource resource) {
            return resource.getFluid() == ModFluids.SPECTRA_SLURRY.get();
        }

        @Override
        protected void onContentsChanged(int index, FluidStack previousContents) {
            markUpdated();
        }
    };
    protected final NonNullList<ItemStack> items;

    protected SpectralBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int slots) {
        super(type, pos, state);
        this.items = NonNullList.withSize(slots, ItemStack.EMPTY);
    }

    /** A player used {@code stack} (possibly empty) on the machine. Server side only. */
    public abstract InteractionResult use(Player player, InteractionHand hand, ItemStack stack);

    public FluidStacksResourceHandler tank() {
        return tank;
    }

    public NonNullList<ItemStack> items() {
        return items;
    }

    /** Millibuckets of spectra slurry in the tank. */
    public int spectra() {
        return (int) tank.getAmountAsLong(0);
    }

    public void setSpectra(int amount) {
        amount = Math.clamp(amount, 0, TANK_CAPACITY);
        tank.set(0, amount == 0 ? FluidResource.EMPTY : FluidResource.of(ModFluids.SPECTRA_SLURRY.get()), amount);
        markUpdated();
    }

    /** Saves the machine and sends its new contents to the clients watching it. */
    protected void markUpdated() {
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    protected static void tell(Player player, String key, Object... args) {
        player.sendSystemMessage(Component.translatable("message.equinemagic." + key, args));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        tank.serialize(output.child("tank"));
        ContainerHelper.saveAllItems(output, items);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        tank.deserialize(input.childOrEmpty("tank"));
        items.clear();
        ContainerHelper.loadAllItems(input, items);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null) Containers.dropContents(level, pos, items);
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        Integer stored = components.get(ModDataComponents.STORED_SPECTRA);
        if (stored != null) tank.set(0, stored == 0 ? FluidResource.EMPTY : FluidResource.of(ModFluids.SPECTRA_SLURRY.get()), Math.min(stored, TANK_CAPACITY));
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (spectra() > 0) components.set(ModDataComponents.STORED_SPECTRA, spectra());
    }
}
