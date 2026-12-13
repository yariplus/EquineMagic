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
 * @param protection  whether the cloud the remote is connected to is protected from other players,
 *                    explosions and pistons
 * @param following   whether the remote can be attached to an entity or block and follow it
 * @param launcher    whether the remote can place a cloudavator where its holder is looking
 */
public record CloudRemoteUpgrades(int range, boolean dimensional, boolean memory, boolean protection, boolean following, boolean launcher) {
    public static final int MAX_RANGE_CHIPS = 3;
    public static final CloudRemoteUpgrades NONE = new CloudRemoteUpgrades(0, false, false, false, false, false);

    public static final Codec<CloudRemoteUpgrades> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.intRange(0, MAX_RANGE_CHIPS).optionalFieldOf("range", 0).forGetter(CloudRemoteUpgrades::range),
            Codec.BOOL.optionalFieldOf("dimensional", false).forGetter(CloudRemoteUpgrades::dimensional),
            Codec.BOOL.optionalFieldOf("memory", false).forGetter(CloudRemoteUpgrades::memory),
            Codec.BOOL.optionalFieldOf("protection", false).forGetter(CloudRemoteUpgrades::protection),
            Codec.BOOL.optionalFieldOf("following", false).forGetter(CloudRemoteUpgrades::following),
            Codec.BOOL.optionalFieldOf("launcher", false).forGetter(CloudRemoteUpgrades::launcher)).apply(i, CloudRemoteUpgrades::new));

    public static final StreamCodec<ByteBuf, CloudRemoteUpgrades> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CloudRemoteUpgrades::range,
            ByteBufCodecs.BOOL, CloudRemoteUpgrades::dimensional,
            ByteBufCodecs.BOOL, CloudRemoteUpgrades::memory,
            ByteBufCodecs.BOOL, CloudRemoteUpgrades::protection,
            ByteBufCodecs.BOOL, CloudRemoteUpgrades::following,
            ByteBufCodecs.BOOL, CloudRemoteUpgrades::launcher,
            CloudRemoteUpgrades::new);

    /**
     * These upgrades with {@code chip} fitted as well, or null if the chip is not a remote upgrade
     * or the remote cannot take another of it. Area chips extend range, a vortex chip crosses
     * dimensions, a target chip gives memory, a dome chip protection, a helix chip following and
     * a plane chip the launcher.
     */
    public CloudRemoteUpgrades with(ESpectralChip chip) {
        return switch (chip) {
            case AREA -> range < MAX_RANGE_CHIPS ? new CloudRemoteUpgrades(range + 1, dimensional, memory, protection, following, launcher) : null;
            case VORTEX -> dimensional ? null : new CloudRemoteUpgrades(range, true, memory, protection, following, launcher);
            case TARGET -> memory ? null : new CloudRemoteUpgrades(range, dimensional, true, protection, following, launcher);
            case DOME -> protection ? null : new CloudRemoteUpgrades(range, dimensional, memory, true, following, launcher);
            case HELIX -> following ? null : new CloudRemoteUpgrades(range, dimensional, memory, protection, true, launcher);
            case PLANE -> launcher ? null : new CloudRemoteUpgrades(range, dimensional, memory, protection, following, true);
            default -> null;
        };
    }
}
