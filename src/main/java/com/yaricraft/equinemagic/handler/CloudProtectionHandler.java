package com.yaricraft.equinemagic.handler;

import java.util.UUID;

import com.yaricraft.equinemagic.world.CloudProtection;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.piston.PistonStructureResolver;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.level.PistonEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

/** Keeps protected cloudavators in place: see {@link CloudProtection}. */
public final class CloudProtectionHandler {
    private CloudProtectionHandler() {}

    /** Only the player a cloud is protected for may break it, which also ends the protection. */
    @SubscribeEvent
    public static void onBreak(BreakBlockEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        CloudProtection protection = CloudProtection.get(level);
        UUID owner = protection.owner(level, event.getPos());
        if (owner == null) return;
        if (owner.equals(event.getPlayer().getUUID())) {
            protection.release(event.getPos());
        } else {
            event.setCanceled(true);
            event.getPlayer().sendSystemMessage(Component.translatable("message.equinemagic.cloud.protected"));
        }
    }

    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        CloudProtection protection = CloudProtection.get(level);
        event.getAffectedBlocks().removeIf(pos -> protection.isProtected(level, pos));
    }

    /** A piston that would push, pull or crush a protected cloud does not move at all. */
    @SubscribeEvent
    public static void onPiston(PistonEvent.Pre event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        PistonStructureResolver structure = event.getStructureHelper();
        if (structure == null || !structure.resolve()) return;
        CloudProtection protection = CloudProtection.get(level);
        for (BlockPos pos : structure.getToPush()) {
            if (protection.isProtected(level, pos)) event.setCanceled(true);
        }
        for (BlockPos pos : structure.getToDestroy()) {
            if (protection.isProtected(level, pos)) event.setCanceled(true);
        }
    }
}
