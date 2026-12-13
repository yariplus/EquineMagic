package com.yaricraft.equinemagic.enums;

import net.minecraft.util.StringRepresentable;

public enum EEquineDust implements StringRepresentable {
    OPAL("opal"),
    BLACK_OPAL("black_opal"),
    CHROMA("chroma"),
    ZIRCON("zircon"),
    ZIRCON_CELESTATE("zircon_celestate"),
    DOLOMITE("dolomite"),
    MAGNESIUM("magnesium_celestate"),
    IMPURE_SPECTRA("spectra_impure"),
    COMMON_SPECTRA("spectra_common"),
    RADIANT_SPECTRA("spectra_radiant"),
    DIRTY_SPECTRA("spectra"),
    AURUM("aurum");

    private final String name;

    EEquineDust(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
