package com.yaricraft.equinemagic.handler;

import com.yaricraft.equinemagic.enums.EEquineDust;
import com.yaricraft.equinemagic.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

/** The extra drops equine magic coaxes out of vanilla mobs and blocks. */
public final class DropHandler {
    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (!(event.getSource().getEntity() instanceof Player)) return;
        LivingEntity entity = event.getEntity();
        EntityType<?> type = entity.getType();
        RandomSource random = entity.getRandom();
        float roll = random.nextFloat();
        if (type == EntityTypes.BAT) {
            if (roll < 0.10F) drop(event, ModItems.WARM_WING);
        } else if (type == EntityTypes.SKELETON || type == EntityTypes.ZOMBIE || type == EntityTypes.CREEPER) {
            if (roll < 0.04F) drop(event, ModItems.DUST_ALICORN);
            if (random.nextFloat() < 0.10F) drop(event, ModItems.DUSTS.get(EEquineDust.CHROMA));
            if (random.nextFloat() < 0.08F) drop(event, ModItems.DUSTS.get(EEquineDust.DIRTY_SPECTRA));
        } else if (type == EntityTypes.BLAZE) {
            if (roll < 0.05F) drop(event, ModItems.WARM_ROD);
        } else if (type == EntityTypes.CHICKEN) {
            if (roll < 0.05F) drop(event, ModItems.WARM_FEATHER);
            if (roll < 0.02F) drop(event, ModItems.WARM_EGG);
        } else if (type == EntityTypes.ENDERMAN) {
            if (roll < 0.05F) drop(event, ModItems.WARM_SCALE);
        } else if (type == EntityTypes.GHAST) {
            if (roll < 0.25F) drop(event, ModItems.WARM_TEAR);
        }
    }

    private static void drop(LivingDropsEvent event, ItemLike item) {
        LivingEntity entity = event.getEntity();
        event.getDrops().add(new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(), new ItemStack(item)));
    }

    @SubscribeEvent
    public static void onBlockDrops(BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof Player)) return;
        BlockState state = event.getState();
        RandomSource random = event.getLevel().getRandom();
        ItemStack extra = ItemStack.EMPTY;
        if (state.is(Blocks.MYCELIUM)) {
            if (random.nextFloat() < 0.05F) extra = new ItemStack(ModItems.WARM_MYCELIUM.get());
        } else if (state.is(BlockTags.LEAVES)) {
            if (random.nextFloat() < 0.04F) extra = new ItemStack(ModItems.WARM_EGG.get());
        } else if ((state.is(Blocks.GOLD_ORE) || state.is(Blocks.DEEPSLATE_GOLD_ORE)) && event.getTool().is(Items.DIAMOND_PICKAXE)) {
            // Nothing half the time, otherwise one or two.
            int count = random.nextInt(2) * (random.nextInt(2) + 1);
            if (count > 0) extra = new ItemStack(ModItems.DUSTS.get(EEquineDust.AURUM).get(), count);
        }
        if (!extra.isEmpty()) {
            BlockPos pos = event.getPos();
            event.getDrops().add(new ItemEntity(event.getLevel(), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, extra));
        }
    }

    private DropHandler() {}
}
