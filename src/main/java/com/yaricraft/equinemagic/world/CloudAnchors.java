package com.yaricraft.equinemagic.world;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.yaricraft.equinemagic.EquineMagic;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.jspecify.annotations.Nullable;

/**
 * Where each block that a cloud remote follows currently stands. A followed block is given an
 * anchor id; the id rides on the block's item while it is carried and is entered here again
 * when the block is put down, so a remote that knows the id finds the block wherever it went.
 * One list for the whole world, saved with the overworld.
 */
public class CloudAnchors extends SavedData {
    private record Entry(UUID id, GlobalPos pos) {
        static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
                UUIDUtil.CODEC.fieldOf("id").forGetter(Entry::id),
                GlobalPos.CODEC.fieldOf("pos").forGetter(Entry::pos)).apply(i, Entry::new));
    }

    private static final Codec<CloudAnchors> CODEC = Entry.CODEC.listOf().xmap(CloudAnchors::new,
            data -> data.placed.entrySet().stream().map(e -> new Entry(e.getKey(), e.getValue())).toList());
    public static final SavedDataType<CloudAnchors> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(EquineMagic.MODID, "cloud_anchors"), CloudAnchors::new, CODEC);

    private final Map<UUID, GlobalPos> placed = new HashMap<>();
    private final Map<GlobalPos, UUID> byPos = new HashMap<>();

    public CloudAnchors() {}

    private CloudAnchors(List<Entry> entries) {
        for (Entry entry : entries) put(entry.id(), entry.pos());
    }

    public static CloudAnchors get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    private void put(UUID id, GlobalPos pos) {
        GlobalPos old = placed.put(id, pos);
        if (old != null) byPos.remove(old);
        UUID displaced = byPos.put(pos, id);
        if (displaced != null && !displaced.equals(id)) placed.remove(displaced);
    }

    /** The anchor id of the block at {@code pos}, giving it a new one if it has none. */
    public UUID anchor(GlobalPos pos) {
        UUID id = byPos.get(pos);
        if (id == null) {
            id = UUID.randomUUID();
            put(id, pos);
            setDirty();
        }
        return id;
    }

    /** Records that the block carrying anchor {@code id} now stands at {@code pos}. */
    public void placedAt(UUID id, GlobalPos pos) {
        put(id, pos);
        setDirty();
    }

    /** Forgets where the anchored block at {@code pos} stood, as it is picked up. Returns its id, or null if the block had none. */
    public @Nullable UUID pickedUp(GlobalPos pos) {
        UUID id = byPos.remove(pos);
        if (id != null) {
            placed.remove(id);
            setDirty();
        }
        return id;
    }

    /**
     * Where the block with anchor {@code id} stands, or null while it is carried as an item or
     * gone. An anchor whose block has vanished without dropping is forgotten here.
     */
    public @Nullable GlobalPos find(MinecraftServer server, UUID id) {
        GlobalPos pos = placed.get(id);
        if (pos == null) return null;
        ServerLevel level = server.getLevel(pos.dimension());
        if (level != null && level.isLoaded(pos.pos()) && level.getBlockState(pos.pos()).isAir()) {
            pickedUp(pos);
            return null;
        }
        return pos;
    }
}
