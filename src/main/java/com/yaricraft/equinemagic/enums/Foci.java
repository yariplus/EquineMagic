package com.yaricraft.equinemagic.enums;

import com.yaricraft.equinemagic.registry.ModBlocks;
import com.yaricraft.equinemagic.registry.ModItems;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;

/** Which focus each of the mod's items and blocks is attuned to. */
public final class Foci {
    private static Map<Item, EEquineFoci> byItem;

    /** The focus of {@code item}, or null if it has none. */
    public static EEquineFoci of(Item item) {
        if (byItem == null) byItem = build();
        return byItem.get(item);
    }

    private static Map<Item, EEquineFoci> build() {
        Map<Item, EEquineFoci> map = new HashMap<>();
        ModItems.DUSTS.values().forEach(i -> put(map, i, EEquineFoci.ELEMENTAL));
        ModItems.GEMS.values().forEach(i -> put(map, i, EEquineFoci.ELEMENTAL));
        ModItems.SHARDS.values().forEach(i -> put(map, i, EEquineFoci.ELEMENTAL));
        ModItems.CHIPS.values().forEach(i -> put(map, i, EEquineFoci.PEGASUS));
        for (ItemLike warm : new ItemLike[] {ModItems.WARM_ROD, ModItems.WARM_EGG, ModItems.WARM_FEATHER, ModItems.WARM_MYCELIUM,
                ModItems.WARM_SCALE, ModItems.WARM_TEAR, ModItems.WARM_WING}) {
            put(map, warm, EEquineFoci.PEGASUS);
        }
        put(map, ModItems.DUST_ALICORN, EEquineFoci.UNICORN);
        put(map, ModItems.BOOK_RESEARCH, EEquineFoci.UNICORN);
        put(map, ModItems.DUST_SILKY, EEquineFoci.PEGACORN);
        put(map, ModItems.DUST_SILKY_GUNPOWDER, EEquineFoci.PEGACORN);
        put(map, ModItems.CRYSTAL_PRIMATIC, EEquineFoci.SHADOW);
        put(map, ModItems.CLOUD_REMOTE, EEquineFoci.PEGASUS);
        put(map, ModItems.AURA_SUMMONER, EEquineFoci.PONY);

        ModBlocks.COMPRESSED.forEach((gem, block) -> put(map, block, switch (gem) {
            case SPECTRA -> EEquineFoci.PEGASUS;
            case BLACK_OPAL -> EEquineFoci.SHADOW;
            default -> EEquineFoci.ELEMENTAL;
        }));
        put(map, ModBlocks.EQUINE_BELL, EEquineFoci.SHADOW);
        put(map, ModBlocks.PEDESTAL, EEquineFoci.ELEMENTAL);
        put(map, ModBlocks.SPECTRAL_CAULDRON, EEquineFoci.PEGASUS);
        put(map, ModBlocks.SPECTRAL_MINER, EEquineFoci.PEGASUS);
        put(map, ModBlocks.SPECTRAL_CANNON, EEquineFoci.PEGASUS);
        return map;
    }

    private static void put(Map<Item, EEquineFoci> map, ItemLike item, EEquineFoci focus) {
        map.put(item.asItem(), focus);
    }

    private Foci() {}
}
