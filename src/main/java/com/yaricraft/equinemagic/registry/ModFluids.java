package com.yaricraft.equinemagic.registry;

import com.yaricraft.equinemagic.EquineMagic;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModFluids {
    public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(NeoForgeRegistries.FLUID_TYPES, EquineMagic.MODID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, EquineMagic.MODID);

    public static final DeferredHolder<FluidType, FluidType> SPECTRA_SLURRY_TYPE = FLUID_TYPES.register("spectra_slurry",
            () -> new FluidType(FluidType.Properties.create().descriptionId("block.equinemagic.spectra_slurry").lightLevel(8)));

    public static final DeferredHolder<Fluid, FlowingFluid> SPECTRA_SLURRY = FLUIDS.register("spectra_slurry",
            () -> new BaseFlowingFluid.Source(properties()));
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_SPECTRA_SLURRY = FLUIDS.register("flowing_spectra_slurry",
            () -> new BaseFlowingFluid.Flowing(properties()));

    public static final DeferredBlock<LiquidBlock> SPECTRA_SLURRY_BLOCK = ModBlocks.BLOCKS.registerBlock("spectra_slurry",
            p -> new LiquidBlock(SPECTRA_SLURRY.get(), p),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).replaceable().noCollision().strength(100.0F)
                    .pushReaction(PushReaction.POPPED).noLootTable().liquid().lightLevel(s -> 8));

    public static final DeferredItem<BucketItem> SPECTRA_SLURRY_BUCKET = ModItems.ITEMS.registerItem("bucket_spectra_slurry",
            p -> new BucketItem(SPECTRA_SLURRY.get(), p), p -> p.craftRemainder(Items.BUCKET).stacksTo(1));

    private static BaseFlowingFluid.Properties properties() {
        return new BaseFlowingFluid.Properties(SPECTRA_SLURRY_TYPE, SPECTRA_SLURRY, FLOWING_SPECTRA_SLURRY)
                .bucket(SPECTRA_SLURRY_BUCKET).block(SPECTRA_SLURRY_BLOCK);
    }

    private ModFluids() {}
}
