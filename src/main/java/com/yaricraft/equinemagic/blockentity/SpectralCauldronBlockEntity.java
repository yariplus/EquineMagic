package com.yaricraft.equinemagic.blockentity;

import com.yaricraft.equinemagic.registry.ModBlockEntities;
import com.yaricraft.equinemagic.registry.ModFluids;
import com.yaricraft.equinemagic.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Melts spectra dust into spectra slurry, 250 mB a dust, and fills buckets from its tank. */
public class SpectralCauldronBlockEntity extends SpectralBlockEntity {
    public static final int COOK_TICKS = 100;
    public static final int SLURRY_PER_DUST = 250;

    private int cookTime;

    public SpectralCauldronBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SPECTRAL_CAULDRON.get(), pos, state, 1);
    }

    @Override
    public InteractionResult use(Player player, InteractionHand hand, ItemStack held) {
        ItemStack dust = items.get(0);
        if (held.isEmpty()) {
            if (player.isShiftKeyDown()) {
                if (dust.isEmpty()) {
                    tell(player, "cauldron.no_dust");
                } else {
                    player.getInventory().placeItemBackInInventory(dust.copy(), Prediction.SERVER_ONLY);
                    items.set(0, ItemStack.EMPTY);
                    markUpdated();
                }
            } else {
                tellStatus(player);
            }
        } else if (held.is(Items.BUCKET)) {
            if (spectra() >= BUCKET) {
                setSpectra(spectra() - BUCKET);
                player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, new ItemStack(ModFluids.SPECTRA_SLURRY_BUCKET.get())));
            } else {
                tell(player, "cauldron.not_enough_fluid");
            }
        } else if (ModItems.isSpectraDust(held.getItem())) {
            if (dust.isEmpty()) {
                items.set(0, held.split(1));
                cookTime = COOK_TICKS;
                tell(player, "cauldron.placed_dust");
                markUpdated();
            } else if (ItemStack.isSameItemSameComponents(dust, held) && dust.getCount() < dust.getMaxStackSize()) {
                dust.grow(1);
                held.shrink(1);
                cookTime = COOK_TICKS;
                tell(player, "cauldron.placed_dust");
                markUpdated();
            } else {
                tell(player, "cauldron.full");
            }
        } else {
            tellStatus(player);
        }
        return InteractionResult.SUCCESS;
    }

    private void tellStatus(Player player) {
        if (spectra() == 0) tell(player, "cauldron.no_spectra");
        else tell(player, "cauldron.spectra", spectra());
        if (items.get(0).isEmpty()) tell(player, "cauldron.no_dusts");
        else tell(player, "cauldron.dusts", items.get(0).getCount());
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SpectralCauldronBlockEntity cauldron) {
        ItemStack dust = cauldron.items.get(0);
        if (dust.isEmpty()) return;
        if (cauldron.cookTime > 0) cauldron.cookTime--;
        if (cauldron.cookTime <= 0 && cauldron.spectra() <= TANK_CAPACITY - SLURRY_PER_DUST) {
            dust.shrink(1);
            if (!dust.isEmpty()) cauldron.cookTime = COOK_TICKS;
            cauldron.setSpectra(cauldron.spectra() + SLURRY_PER_DUST);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("cook_time", cookTime);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        cookTime = input.getIntOr("cook_time", 0);
    }
}
