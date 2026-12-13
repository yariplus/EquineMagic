package com.yaricraft.equinemagic.registry;

import com.mojang.serialization.Codec;
import com.yaricraft.equinemagic.EquineMagic;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {
    public static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, EquineMagic.MODID);

    /** On a cloud remote: the cloudavator the holder last rode. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<BlockPos>> LAST_CLOUD = COMPONENTS.registerComponentType("last_cloud",
            b -> b.persistent(BlockPos.CODEC).networkSynchronized(BlockPos.STREAM_CODEC));

    /** On a spectral machine's item: the millibuckets of spectra slurry kept in its tank. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> STORED_SPECTRA = COMPONENTS.registerComponentType("stored_spectra",
            b -> b.persistent(Codec.intRange(0, Integer.MAX_VALUE)).networkSynchronized(ByteBufCodecs.VAR_INT));

    private ModDataComponents() {}
}
