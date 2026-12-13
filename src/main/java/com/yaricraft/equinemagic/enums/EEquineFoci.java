package com.yaricraft.equinemagic.enums;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** The kind of equine magic an item or block is attuned to. Shown on its tooltip. */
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
