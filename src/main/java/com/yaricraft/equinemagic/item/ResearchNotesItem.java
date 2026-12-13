package com.yaricraft.equinemagic.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/** Equine Research Notes. For now every block they are used on is judged irrelevant to the research. */
public class ResearchNotesItem extends Item {
    public ResearchNotesItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!context.getLevel().isClientSide() && context.getPlayer() != null) {
            Component block = context.getLevel().getBlockState(context.getClickedPos()).getBlock().getName();
            context.getPlayer().sendSystemMessage(Component.translatable("message.equinemagic.research.irrelevant", block));
        }
        return InteractionResult.SUCCESS;
    }
}
