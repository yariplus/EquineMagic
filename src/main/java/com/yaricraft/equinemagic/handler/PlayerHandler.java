package com.yaricraft.equinemagic.handler;

import com.yaricraft.equinemagic.player.EquineMagicPlayer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class PlayerHandler {
    /** Each tick a player regains one magic, up to the cap, and sheds one darkness. */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        EquineMagicPlayer data = EquineMagicPlayer.get(player);
        data.withMagic(data.magic() + 1).withDarkness(data.darkness() - 1).set(player);
    }

    private PlayerHandler() {}
}
