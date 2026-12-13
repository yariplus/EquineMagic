package com.yaricraft.equinemagic.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.yaricraft.equinemagic.enums.ESpectralChip;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * The upgrades fitted to a cloud remote.
 *
 * @param range       range chips fitted, each doubling the remote's reach, up to {@link #MAX_RANGE_CHIPS}
 * @param dimensional whether the remote can return its holder to a cloud in another dimension
 * @param memory      whether the remote keeps its cloud after returning to it
 */
public record CloudRemoteUpgrades(int range, boolean dimensional, boolean memory) {
    public static final int MAX_RANGE_CHIPS = 3;
    public static final CloudRemoteUpgrades NONE = new CloudRemoteUpgrades(0, false, false);

    public static final Codec<CloudRemoteUpgrades> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.intRange(0, MAX_RANGE_CHIPS).optionalFieldOf("range", 0).forGetter(CloudRemoteUpgrades::range),
            Codec.BOOL.optionalFieldOf("dimensional", false).forGetter(CloudRemoteUpgrades::dimensional),
            Codec.BOOL.optionalFieldOf("memory", false).forGetter(CloudRemoteUpgrades::memory)).apply(i, CloudRemoteUpgrades::new));

    public static final StreamCodec<ByteBuf, CloudRemoteUpgrades> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CloudRemoteUpgrades::range,
            ByteBufCodecs.BOOL, CloudRemoteUpgrades::dimensional,
            ByteBufCodecs.BOOL, CloudRemoteUpgrades::memory,
            CloudRemoteUpgrades::new);

    /**
     * These upgrades with {@code chip} fitted as well, or null if the chip is not a remote upgrade
     * or the remote cannot take another of it. Area chips extend range, a vortex chip crosses
     * dimensions and a target chip gives memory.
     */
    public CloudRemoteUpgrades with(ESpectralChip chip) {
        return switch (chip) {
            case AREA -> range < MAX_RANGE_CHIPS ? new CloudRemoteUpgrades(range + 1, dimensional, memory) : null;
            case VORTEX -> dimensional ? null : new CloudRemoteUpgrades(range, true, memory);
            case TARGET -> memory ? null : new CloudRemoteUpgrades(range, dimensional, true);
            default -> null;
        };
    }
}
