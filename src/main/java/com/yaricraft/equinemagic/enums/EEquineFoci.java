package com.yaricraft.equinemagic.enums;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * The kind of equine magic an item or block is attuned to, shown on its tooltip, and the kind a
 * player has chosen to follow.
 */
public enum EEquineFoci {
    PONY(ChatFormatting.AQUA),
    PEGASUS(ChatFormatting.GOLD),
    UNICORN(ChatFormatting.LIGHT_PURPLE),
    PEGACORN(ChatFormatting.GOLD, ChatFormatting.LIGHT_PURPLE),
    EQUICORN(ChatFormatting.AQUA, ChatFormatting.LIGHT_PURPLE),
    PEGAQUINE(ChatFormatting.GOLD, ChatFormatting.AQUA),
    ELEMENTAL(ChatFormatting.WHITE),
    CHAOTIC(ChatFormatting.GREEN),
    SHADOW(ChatFormatting.DARK_PURPLE);

    /** The foci a player can choose between, in the order a statue offers them. */
    public static final List<EEquineFoci> SELECTABLE = List.of(PONY, PEGASUS, UNICORN);

    public static final Codec<EEquineFoci> CODEC = Codec.stringResolver(
            focus -> focus.name().toLowerCase(Locale.ROOT),
            name -> Arrays.stream(values()).filter(focus -> focus.name().equalsIgnoreCase(name)).findFirst().orElse(null));
    public static final StreamCodec<ByteBuf, EEquineFoci> STREAM_CODEC = ByteBufCodecs.idMapper(
            id -> values()[Math.clamp(id, 0, values().length - 1)], EEquineFoci::ordinal);

    private final ChatFormatting[] colors;

    EEquineFoci(ChatFormatting... colors) {
        this.colors = colors;
    }

    private static String nameOf(ChatFormatting color) {
        return switch (color) {
            case AQUA -> "pony";
            case GOLD -> "pegasus";
            case LIGHT_PURPLE -> "unicorn";
            case WHITE -> "elemental";
            case GREEN -> "chaotic";
            default -> "shadow";
        };
    }

    /** The selectable focus offered after this one. A focus that is not selectable leads to the first. */
    public EEquineFoci nextSelectable() {
        return SELECTABLE.get((SELECTABLE.indexOf(this) + 1) % SELECTABLE.size());
    }

    /** The coloured focus name, e.g. "Pegasus, Unicorn" for a mixed focus. */
    public MutableComponent displayName() {
        MutableComponent text = Component.empty();
        for (int i = 0; i < colors.length; i++) {
            if (i > 0) text.append(Component.literal(", ").withStyle(ChatFormatting.GRAY));
            text.append(Component.translatable("focus.equinemagic." + nameOf(colors[i])).withStyle(colors[i]));
        }
        return text;
    }
}
