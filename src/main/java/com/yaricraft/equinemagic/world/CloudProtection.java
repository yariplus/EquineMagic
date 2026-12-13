package com.yaricraft.equinemagic.world;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.yaricraft.equinemagic.EquineMagic;
import com.yaricraft.equinemagic.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.jspecify.annotations.Nullable;

/**
 * The cloudavators of one dimension that a cloud remote with a dome chip is connected to, and
 * who connected each. A protected cloud can be broken only by that player, and not by
 * explosions or pistons. Saved with the dimension.
 */
public class CloudProtection extends SavedData {
    private record Entry(BlockPos pos, UUID owner) {
        static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
                BlockPos.CODEC.fieldOf("pos").forGetter(Entry::pos),
                UUIDUtil.CODEC.fieldOf("owner").forGetter(Entry::owner)).apply(i, Entry::new));
    }

    private static final Codec<CloudProtection> CODEC = Entry.CODEC.listOf().xmap(CloudProtection::new,
            data -> data.owners.entrySet().stream().map(e -> new Entry(e.getKey(), e.getValue())).toList());
    public static final SavedDataType<CloudProtection> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(EquineMagic.MODID, "cloud_protection"), CloudProtection::new, CODEC);

    private final Map<BlockPos, UUID> owners = new HashMap<>();

    public CloudProtection() {}

    private CloudProtection(List<Entry> entries) {
        for (Entry entry : entries) owners.put(entry.pos(), entry.owner());
    }

    public static CloudProtection get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    /** The protection data of the dimension {@code cloud} is in, or null if that dimension is not loaded. */
    public static @Nullable CloudProtection get(MinecraftServer server, GlobalPos cloud) {
        ServerLevel level = server.getLevel(cloud.dimension());
        return level == null ? null : get(level);
    }

    /** Protects the cloudavator at {@code pos} for {@code owner}, replacing any earlier owner. */
    public void protect(BlockPos pos, UUID owner) {
        owners.put(pos.immutable(), owner);
        setDirty();
    }

    public void release(BlockPos pos) {
        if (owners.remove(pos) != null) setDirty();
    }

    /**
     * Who the block at {@code pos} is protected for, or null if it is not protected. A position
     * that no longer holds a cloudavator loses its protection here.
     */
    public @Nullable UUID owner(ServerLevel level, BlockPos pos) {
        UUID owner = owners.get(pos);
        if (owner != null && !level.getBlockState(pos).is(ModBlocks.CLOUDAVATOR.get())) {
            release(pos);
            return null;
        }
        return owner;
    }

    public boolean isProtected(ServerLevel level, BlockPos pos) {
        return owner(level, pos) != null;
    }
}
