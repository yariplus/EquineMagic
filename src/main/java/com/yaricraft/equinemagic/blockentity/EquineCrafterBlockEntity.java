package com.yaricraft.equinemagic.blockentity;

import com.yaricraft.equinemagic.enums.EEquineDust;
import com.yaricraft.equinemagic.enums.ESpectralChip;
import com.yaricraft.equinemagic.registry.ModBlockEntities;
import com.yaricraft.equinemagic.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Spectral Fabricator. Given chroma dust and a pattern item it fabricates the spectral chip
 * that pattern stands for and pops it out of its top.
 */
public class EquineCrafterBlockEntity extends SpectralBlockEntity {
    public static final int DUST = 0;
    public static final int PATTERN = 1;

    public EquineCrafterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.EQUINE_CRAFTER.get(), pos, state, 2);
    }

    /** The chip a pattern item fabricates, or null if the item is no pattern. */
    public static ESpectralChip chipFor(Item pattern) {
        if (pattern == ModItems.DUST_SILKY.get()) return ESpectralChip.SILK;
        if (pattern == Items.STONE) return ESpectralChip.FILL;
        if (pattern == Items.STONE_SLAB) return ESpectralChip.PLANE;
        if (pattern == Items.BOWL) return ESpectralChip.DOME;
        if (pattern == Items.COMPASS) return ESpectralChip.AREA;
        if (pattern == Items.ENDER_PEARL) return ESpectralChip.VORTEX;
        if (pattern == Items.TARGET) return ESpectralChip.TARGET;
        if (pattern == Items.LEAD) return ESpectralChip.HELIX;
        return null;
    }

    @Override
    public InteractionResult use(Player player, InteractionHand hand, ItemStack held) {
        if (held.is(ModItems.DUSTS.get(EEquineDust.CHROMA).get())) {
            place(player, held, DUST, "crafter.placed_dust", "crafter.has_dust");
        } else if (chipFor(held.getItem()) != null) {
            place(player, held, PATTERN, "crafter.placed_pattern", "crafter.has_pattern");
        } else if (items.get(DUST).isEmpty() && items.get(PATTERN).isEmpty()) {
            tell(player, "crafter.empty");
        } else {
            tell(player, "crafter.contains");
            if (!items.get(DUST).isEmpty()) tell(player, "crafter.dust", items.get(DUST).getCount());
            if (!items.get(PATTERN).isEmpty()) tell(player, "crafter.pattern", items.get(PATTERN).getHoverName());
        }
        return InteractionResult.SUCCESS;
    }

    private void place(Player player, ItemStack held, int slot, String placed, String occupied) {
        if (items.get(slot).isEmpty()) {
            items.set(slot, held.split(1));
            tell(player, placed);
            markUpdated();
        } else {
            tell(player, occupied);
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, EquineCrafterBlockEntity crafter) {
        ItemStack dust = crafter.items.get(DUST);
        ItemStack pattern = crafter.items.get(PATTERN);
        if (dust.isEmpty() || pattern.isEmpty()) return;
        ESpectralChip chip = chipFor(pattern.getItem());
        if (chip == null) return;
        dust.shrink(1);
        pattern.shrink(1);
        level.addFreshEntity(new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5, new ItemStack(ModItems.CHIPS.get(chip).get())));
        crafter.markUpdated();
    }
}
