package com.yaricraft.equinemagic.registry;

import com.mojang.serialization.Codec;
import com.yaricraft.equinemagic.EquineMagic;
import com.yaricraft.equinemagic.item.CloudRemoteTarget;
import com.yaricraft.equinemagic.item.CloudRemoteUpgrades;
import java.util.UUID;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {
    public static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, EquineMagic.MODID);

    /** On a cloud remote: the cloudavator the holder last rode, and the dimension it is in. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GlobalPos>> LAST_CLOUD = COMPONENTS.registerComponentType("last_cloud",
            b -> b.persistent(GlobalPos.CODEC).networkSynchronized(GlobalPos.STREAM_CODEC));

    /** On a cloud remote: the upgrade chips fitted to it. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CloudRemoteUpgrades>> REMOTE_UPGRADES = COMPONENTS.registerComponentType("remote_upgrades",
            b -> b.persistent(CloudRemoteUpgrades.CODEC).networkSynchronized(CloudRemoteUpgrades.STREAM_CODEC));

    /** On a spectral machine's item: the millibuckets of spectra slurry kept in its tank. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> STORED_SPECTRA = COMPONENTS.registerComponentType("stored_spectra",
            b -> b.persistent(Codec.intRange(0, Integer.MAX_VALUE)).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** On a cloud remote: the entity or block it follows in place of a fixed cloudavator. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CloudRemoteTarget>> FOLLOWING = COMPONENTS.registerComponentType("following",
            b -> b.persistent(CloudRemoteTarget.CODEC).networkSynchronized(CloudRemoteTarget.STREAM_CODEC));

    /** On the item of a block a cloud remote follows: the block's anchor id, kept while it is carried. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> ANCHOR_ID = COMPONENTS.registerComponentType("anchor_id",
            b -> b.persistent(UUIDUtil.CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC));

    private ModDataComponents() {}
}
