package com.yaricraft.equinemagic.registry;

import com.yaricraft.equinemagic.EquineMagic;
import com.yaricraft.equinemagic.enums.EElementalShard;
import com.yaricraft.equinemagic.enums.EEquineDust;
import com.yaricraft.equinemagic.enums.EEquineGem;
import com.yaricraft.equinemagic.enums.ESpectralChip;
import com.yaricraft.equinemagic.item.AlicornDustItem;
import com.yaricraft.equinemagic.item.AuraSummonerItem;
import com.yaricraft.equinemagic.item.CloudRemoteItem;
import com.yaricraft.equinemagic.item.ResearchNotesItem;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EquineMagic.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, EquineMagic.MODID);

    public static final Map<EEquineDust, DeferredItem<Item>> DUSTS = new EnumMap<>(EEquineDust.class);
    public static final Map<EEquineGem, DeferredItem<Item>> GEMS = new EnumMap<>(EEquineGem.class);
    public static final Map<EElementalShard, DeferredItem<Item>> SHARDS = new EnumMap<>(EElementalShard.class);
    public static final Map<ESpectralChip, DeferredItem<Item>> CHIPS = new EnumMap<>(ESpectralChip.class);

    static {
        for (EEquineDust dust : EEquineDust.values()) DUSTS.put(dust, ITEMS.registerSimpleItem("equine_dust_" + dust.getSerializedName()));
        for (EEquineGem gem : EEquineGem.values()) GEMS.put(gem, ITEMS.registerSimpleItem("equine_gem_" + gem.getSerializedName()));
        for (EElementalShard shard : EElementalShard.values()) SHARDS.put(shard, ITEMS.registerSimpleItem("elemental_shard_" + shard.getSerializedName()));
        for (ESpectralChip chip : ESpectralChip.values()) CHIPS.put(chip, ITEMS.registerSimpleItem("spectral_chip_" + chip.getSerializedName()));
    }

    public static final DeferredItem<Item> WARM_ROD = ITEMS.registerSimpleItem("warm_rod");
    public static final DeferredItem<Item> WARM_EGG = ITEMS.registerSimpleItem("warm_egg");
    public static final DeferredItem<Item> WARM_FEATHER = ITEMS.registerSimpleItem("warm_feather");
    public static final DeferredItem<Item> WARM_MYCELIUM = ITEMS.registerSimpleItem("warm_mycelium");
    public static final DeferredItem<Item> WARM_SCALE = ITEMS.registerSimpleItem("warm_scale");
    public static final DeferredItem<Item> WARM_TEAR = ITEMS.registerSimpleItem("warm_tear");
    public static final DeferredItem<Item> WARM_WING = ITEMS.registerSimpleItem("warm_wing");

    public static final DeferredItem<AlicornDustItem> DUST_ALICORN = ITEMS.registerItem("dust_alicorn", AlicornDustItem::new);
    public static final DeferredItem<Item> DUST_SILKY = ITEMS.registerSimpleItem("dust_silky");
    public static final DeferredItem<Item> DUST_SILKY_GUNPOWDER = ITEMS.registerSimpleItem("dust_silky_gunpowder");
    public static final DeferredItem<ResearchNotesItem> BOOK_RESEARCH = ITEMS.registerItem("book_research", ResearchNotesItem::new);
    public static final DeferredItem<Item> CRYSTAL_PRIMATIC = ITEMS.registerSimpleItem("crystal_primatic");
    public static final DeferredItem<Item> ARMOR_CHROMA = ITEMS.registerItem("armor_chroma", Item::new,
            p -> p.humanoidArmor(ModArmorMaterials.CHROMA, ArmorType.CHESTPLATE));
    public static final DeferredItem<CloudRemoteItem> CLOUD_REMOTE = ITEMS.registerItem("cloud_remote", CloudRemoteItem::new, p -> p.stacksTo(1));
    public static final DeferredItem<AuraSummonerItem> AURA_SUMMONER = ITEMS.registerItem("aura_summoner", AuraSummonerItem::new);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("equinemagic", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.equinemagic"))
            .icon(() -> DUST_ALICORN.get().getDefaultInstance())
            .displayItems((parameters, output) -> ITEMS.getEntries().forEach(item -> output.accept(item.get())))
            .build());

    /** Whether {@code item} is a spectral chip, and which. */
    public static ESpectralChip chipOf(Item item) {
        for (Map.Entry<ESpectralChip, DeferredItem<Item>> entry : CHIPS.entrySet()) {
            if (entry.getValue().get() == item) return entry.getKey();
        }
        return null;
    }

    public static boolean isSpectraDust(Item item) {
        return item == DUSTS.get(EEquineDust.DIRTY_SPECTRA).get() || item == DUSTS.get(EEquineDust.IMPURE_SPECTRA).get()
                || item == DUSTS.get(EEquineDust.COMMON_SPECTRA).get() || item == DUSTS.get(EEquineDust.RADIANT_SPECTRA).get();
    }

    private ModItems() {}
}
