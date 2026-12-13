package com.yaricraft.equinemagic.gametest;

import com.mojang.serialization.JsonOps;
import com.yaricraft.equinemagic.enums.EEquineFoci;
import com.yaricraft.equinemagic.player.EquineMagicPlayer;
import com.yaricraft.equinemagic.registry.ModBlocks;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Tests of the player's selectable focus. */
public final class FocusTests {
    private FocusTests() {}

    public static void init() {
        EquineMagicTests.add("statue_cycles_focus", 20, FocusTests::statueCyclesFocus);
        EquineMagicTests.add("focus_is_saved_and_synced", 20, FocusTests::focusIsSavedAndSynced);
    }

    /** Each use of a statue moves the player to the next selectable focus, and round again. */
    private static void statueCyclesFocus(GameTestHelper helper) {
        BlockPos pos = new BlockPos(3, 1, 3);
        helper.setBlock(pos, ModBlocks.EQUINE_STATUE.get());
        Player player = EquineMagicTests.playerHolding(helper, ItemStack.EMPTY);
        helper.assertValueEqual(EquineMagicPlayer.get(player).focus(), EEquineFoci.PONY, "starting focus");
        for (EEquineFoci expected : new EEquineFoci[] {EEquineFoci.PEGASUS, EEquineFoci.UNICORN, EEquineFoci.PONY}) {
            helper.useBlock(pos, player);
            helper.assertValueEqual(EquineMagicPlayer.get(player).focus(), expected, "focus after using the statue");
        }
        helper.succeed();
    }

    /** The focus survives being written to a save and being sent to a client, with the levels intact. */
    private static void focusIsSavedAndSynced(GameTestHelper helper) {
        EquineMagicPlayer data = new EquineMagicPlayer(12, 3, 250, EEquineFoci.UNICORN);
        EquineMagicPlayer loaded = EquineMagicPlayer.CODEC.codec().parse(JsonOps.INSTANCE,
                EquineMagicPlayer.CODEC.codec().encodeStart(JsonOps.INSTANCE, data).getOrThrow()).getOrThrow();
        helper.assertValueEqual(loaded, data, "data read back from a save");
        ByteBuf buffer = Unpooled.buffer();
        EquineMagicPlayer.STREAM_CODEC.encode(buffer, data);
        helper.assertValueEqual(EquineMagicPlayer.STREAM_CODEC.decode(buffer), data, "data received by a client");
        helper.succeed();
    }
}
