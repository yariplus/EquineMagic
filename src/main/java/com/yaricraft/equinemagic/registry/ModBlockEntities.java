package com.yaricraft.equinemagic.registry;

import com.yaricraft.equinemagic.EquineMagic;
import com.yaricraft.equinemagic.blockentity.EquineCrafterBlockEntity;
import com.yaricraft.equinemagic.blockentity.SpectralBlockEntity;
import com.yaricraft.equinemagic.blockentity.SpectralCannonBlockEntity;
import com.yaricraft.equinemagic.blockentity.SpectralCauldronBlockEntity;
import com.yaricraft.equinemagic.blockentity.SpectralMinerBlockEntity;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EquineMagic.MODID);

    public static final Supplier<BlockEntityType<SpectralCauldronBlockEntity>> SPECTRAL_CAULDRON = BLOCK_ENTITIES.register("spectral_cauldron",
            () -> new BlockEntityType<>(SpectralCauldronBlockEntity::new, ModBlocks.SPECTRAL_CAULDRON.get()));
    public static final Supplier<BlockEntityType<EquineCrafterBlockEntity>> EQUINE_CRAFTER = BLOCK_ENTITIES.register("equine_crafter",
            () -> new BlockEntityType<>(EquineCrafterBlockEntity::new, ModBlocks.EQUINE_CRAFTER.get()));
    public static final Supplier<BlockEntityType<SpectralMinerBlockEntity>> SPECTRAL_MINER = BLOCK_ENTITIES.register("spectral_miner",
            () -> new BlockEntityType<>(SpectralMinerBlockEntity::new, ModBlocks.SPECTRAL_MINER.get()));
    public static final Supplier<BlockEntityType<SpectralCannonBlockEntity>> SPECTRAL_CANNON = BLOCK_ENTITIES.register("spectral_cannon",
            () -> new BlockEntityType<>(SpectralCannonBlockEntity::new, ModBlocks.SPECTRAL_CANNON.get()));

    /** Every spectral machine offers its slurry tank to pipes on all sides. */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, SPECTRAL_CAULDRON.get(), (be, side) -> be.tank());
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, EQUINE_CRAFTER.get(), (be, side) -> be.tank());
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, SPECTRAL_MINER.get(), (be, side) -> be.tank());
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, SPECTRAL_CANNON.get(), (be, side) -> be.tank());
    }

    private ModBlockEntities() {}
}
