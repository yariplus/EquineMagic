package com.yaricraft.equinemagic.enums;

import net.minecraft.util.StringRepresentable;

public enum ESpectralChip implements StringRepresentable {
    AREA("area"),
    DOME("dome"),
    FILL("fill"),
    GRIND("grind"),
    HELIX("helix"),
    PLANE("plane"),
    SILK("silk"),
    TARGET("target"),
    TILES("tiles"),
    VORTEX("vortex");

    private final String name;

    ESpectralChip(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
