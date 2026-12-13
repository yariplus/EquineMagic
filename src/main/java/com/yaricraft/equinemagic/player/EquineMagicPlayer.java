package com.yaricraft.equinemagic.player;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.yaricraft.equinemagic.enums.EEquineFoci;
import com.yaricraft.equinemagic.registry.ModAttachments;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;

/**
 * A player's equine magic levels and chosen focus. Immutable: change it with the {@code with...} methods and
 * {@link #set}, which also syncs the new value to that player's client.
 */
public record EquineMagicPlayer(int magic, int chaos, int darkness, EEquineFoci focus) {
    public static final int MAX_MAGIC = 50;
    public static final int MAX_DARKNESS = 500;

    public static final EquineMagicPlayer DEFAULT = new EquineMagicPlayer(0, 0, 0, EEquineFoci.PONY);

    public static final MapCodec<EquineMagicPlayer> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.INT.optionalFieldOf("magic", 0).forGetter(EquineMagicPlayer::magic),
            Codec.INT.optionalFieldOf("chaos", 0).forGetter(EquineMagicPlayer::chaos),
            Codec.INT.optionalFieldOf("darkness", 0).forGetter(EquineMagicPlayer::darkness),
            EEquineFoci.CODEC.optionalFieldOf("focus", EEquineFoci.PONY).forGetter(EquineMagicPlayer::focus)).apply(i, EquineMagicPlayer::new));

    public static final StreamCodec<ByteBuf, EquineMagicPlayer> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, EquineMagicPlayer::magic,
            ByteBufCodecs.VAR_INT, EquineMagicPlayer::chaos,
            ByteBufCodecs.VAR_INT, EquineMagicPlayer::darkness,
            EEquineFoci.STREAM_CODEC, EquineMagicPlayer::focus,
            EquineMagicPlayer::new);

    public static EquineMagicPlayer get(Player player) {
        return player.getData(ModAttachments.PLAYER);
    }

    public void set(Player player) {
        if (!equals(get(player))) player.setData(ModAttachments.PLAYER, this);
    }

    public EquineMagicPlayer withMagic(int magic) {
        return new EquineMagicPlayer(Math.clamp(magic, 0, MAX_MAGIC), chaos, darkness, focus);
    }

    public EquineMagicPlayer withDarkness(int darkness) {
        return new EquineMagicPlayer(magic, chaos, Math.clamp(darkness, 0, MAX_DARKNESS), focus);
    }

    public EquineMagicPlayer withFocus(EEquineFoci focus) {
        return new EquineMagicPlayer(magic, chaos, darkness, focus);
    }

    /** Spends {@code cost} magic if the player has it. Returns whether it was spent. */
    public static boolean spendMagic(Player player, int cost) {
        EquineMagicPlayer data = get(player);
        if (data.magic < cost) return false;
        data.withMagic(data.magic - cost).set(player);
        return true;
    }

    public static void addDarkness(Player player, int amount) {
        EquineMagicPlayer data = get(player);
        data.withDarkness(data.darkness + amount).set(player);
    }
}
