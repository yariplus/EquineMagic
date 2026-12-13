package com.yaricraft.equinemagic.registry;

import com.yaricraft.equinemagic.EquineMagic;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

public final class ModArmorMaterials {
    public static final TagKey<Item> REPAIRS_CHROMA_ARMOR = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(EquineMagic.MODID, "repairs_chroma_armor"));

    /** Worn chroma armor has no art of its own yet, so it borrows the iron armor layers. */
    public static final ArmorMaterial CHROMA = new ArmorMaterial(20,
            Map.of(ArmorType.HELMET, 4, ArmorType.CHESTPLATE, 9, ArmorType.LEGGINGS, 7, ArmorType.BOOTS, 4),
            15, SoundEvents.ARMOR_EQUIP_IRON, 0.0F, 0.0F, REPAIRS_CHROMA_ARMOR, EquipmentAssets.IRON);

    private ModArmorMaterials() {}
}
