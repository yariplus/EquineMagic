package com.yaricraft.equinemagic.item;

import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * What a cloud remote follows.
 *
 * @param id     the entity's UUID, or the block's anchor id
 * @param entity whether {@code id} names an entity rather than a block
 */
public record CloudRemoteTarget(UUID id, boolean entity) {
    public static final Codec<CloudRemoteTarget> CODEC = RecordCodecBuilder.create(i -> i.group(
            UUIDUtil.CODEC.fieldOf("id").forGetter(CloudRemoteTarget::id),
            Codec.BOOL.fieldOf("entity").forGetter(CloudRemoteTarget::entity)).apply(i, CloudRemoteTarget::new));

    public static final StreamCodec<ByteBuf, CloudRemoteTarget> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, CloudRemoteTarget::id,
            ByteBufCodecs.BOOL, CloudRemoteTarget::entity,
            CloudRemoteTarget::new);
}
