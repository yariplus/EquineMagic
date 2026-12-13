package com.yaricraft.equinemagic.enums;

import net.minecraft.util.StringRepresentable;

public enum EEquineOre implements StringRepresentable {
    OPAL("opal"),
    ZIRCON("zircon"),
    DOLOMITE("dolomite"),
    SPECTRA("spectra");

    private final String name;

    EEquineOre(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
