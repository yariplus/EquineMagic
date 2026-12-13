package com.yaricraft.equinemagic.item;

import java.util.UUID;
import java.util.function.Consumer;

import com.yaricraft.equinemagic.registry.ModDataComponents;
import com.yaricraft.equinemagic.world.CloudAnchors;
import net.minecraft.ChatFormatting;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;

/**
 * The item of a block a cloud remote can follow. If the item carries an anchor id, placing it
 * tells {@link CloudAnchors} where the block now stands.
 */
public class AnchoredBlockItem extends BlockItem {
    public AnchoredBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult place(BlockPlaceContext context) {
        // Read the id first: placing uses the stack up.
        UUID anchor = context.getItemInHand().get(ModDataComponents.ANCHOR_ID);
        InteractionResult result = super.place(context);
        if (anchor != null && result.consumesAction() && context.getLevel() instanceof ServerLevel level) {
            CloudAnchors.get(level.getServer()).placedAt(anchor, GlobalPos.of(level.dimension(), context.getClickedPos().immutable()));
        }
        return result;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        if (stack.has(ModDataComponents.ANCHOR_ID)) {
            tooltip.accept(Component.translatable("tooltip.equinemagic.anchored").withStyle(ChatFormatting.GOLD));
        }
    }
}
