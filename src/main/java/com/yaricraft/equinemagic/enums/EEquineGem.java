package com.yaricraft.equinemagic.enums;

import net.minecraft.util.StringRepresentable;

public enum EEquineGem implements StringRepresentable {
    OPAL("opal"),
    BLACK_OPAL("black_opal"),
    CHROMA("chroma"),
    ZIRCON("zircon"),
    DOLOMITE("dolomite"),
    HAFNIUM("hafnium"),
    SPECTRA("spectra");

    private final String name;

    EEquineGem(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
