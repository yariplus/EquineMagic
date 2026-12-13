package com.yaricraft.equinemagic.handler;

import java.util.UUID;

import com.yaricraft.equinemagic.registry.ModDataComponents;
import com.yaricraft.equinemagic.world.CloudAnchors;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

/** Moves a followed block's anchor id onto its item when the block is broken: see {@link CloudAnchors}. */
public final class CloudAnchorHandler {
    private CloudAnchorHandler() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBlockDrops(BlockDropsEvent event) {
        UUID anchor = CloudAnchors.get(event.getLevel().getServer()).pickedUp(GlobalPos.of(event.getLevel().dimension(), event.getPos()));
        if (anchor == null || event.isCanceled()) return;
        Item item = event.getState().getBlock().asItem();
        for (ItemEntity drop : event.getDrops()) {
            if (drop.getItem().is(item)) {
                // One block was broken, so only one item of a stacked drop may carry its id.
                if (drop.getItem().getCount() == 1) {
                    drop.getItem().set(ModDataComponents.ANCHOR_ID, anchor);
                    return;
                }
            }
        }
    }
}
