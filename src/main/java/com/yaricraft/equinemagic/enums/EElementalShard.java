package com.yaricraft.equinemagic.enums;

import net.minecraft.util.StringRepresentable;

public enum EElementalShard implements StringRepresentable {
    ORANGE("orange"),
    BLUE("blue"),
    RED("red"),
    VIOLET("violet"),
    PINK("pink"),
    GREEN("green"),
    WHITE("white"),
    BLACK("primatic");

    private final String name;

    EElementalShard(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
