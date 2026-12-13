package com.yaricraft.equinemagic.gametest;

import com.yaricraft.equinemagic.blockentity.EquineCrafterBlockEntity;
import com.yaricraft.equinemagic.blockentity.SpectralBlockEntity;
import com.yaricraft.equinemagic.blockentity.SpectralCauldronBlockEntity;
import com.yaricraft.equinemagic.enums.EEquineDust;
import com.yaricraft.equinemagic.registry.ModBlocks;
import com.yaricraft.equinemagic.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.TagValueInput;

/**
 * Tests that what a machine sends to clients matches what it holds, since the item renderer
 * draws from the client's copy.
 */
public final class MachineSyncTests {
    private static final BlockPos POS = new BlockPos(3, 1, 3);

    private MachineSyncTests() {}

    public static void init() {
        EquineMagicTests.add("cauldron_syncs_items", 140, MachineSyncTests::cauldronSyncsItems);
        EquineMagicTests.add("crafter_syncs_items", 40, MachineSyncTests::crafterSyncsItems);
    }

    /** Feeds the machine's current update tag to {@code client}, as the update packet does on a client. */
    private static void sync(GameTestHelper helper, SpectralBlockEntity server, SpectralBlockEntity client) {
        client.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(),
                server.getUpdateTag(helper.getLevel().registryAccess())));
    }

    private static void assertSlot(GameTestHelper helper, SpectralBlockEntity client, int slot, Item item, String what) {
        ItemStack stack = client.items().get(slot);
        helper.assertTrue(item == null ? stack.isEmpty() : stack.is(item), what + ", but the client copy holds " + stack);
    }

    /** A client sees the dust go into the cauldron, and sees it gone once it has cooked. */
    private static void cauldronSyncsItems(GameTestHelper helper) {
        Item dust = ModItems.DUSTS.get(EEquineDust.DIRTY_SPECTRA).get();
        helper.setBlock(POS, ModBlocks.SPECTRAL_CAULDRON.get());
        SpectralCauldronBlockEntity server = helper.getBlockEntity(POS, SpectralCauldronBlockEntity.class);
        SpectralCauldronBlockEntity client = new SpectralCauldronBlockEntity(server.getBlockPos(), server.getBlockState());
        helper.useBlock(POS, EquineMagicTests.playerHolding(helper, new ItemStack(dust)));
        sync(helper, server, client);
        assertSlot(helper, client, 0, dust, "the dust should show after it is placed");
        helper.succeedWhen(() -> {
            helper.assertTrue(server.items().get(0).isEmpty(), "the dust should cook away");
            sync(helper, server, client);
            assertSlot(helper, client, 0, null, "the dust should vanish once cooked");
            helper.assertValueEqual(client.spectra(), SpectralCauldronBlockEntity.SLURRY_PER_DUST, "slurry on the client");
        });
    }

    /** A client sees each item go into the fabricator, and both gone once the chip is made. */
    private static void crafterSyncsItems(GameTestHelper helper) {
        Item dust = ModItems.DUSTS.get(EEquineDust.CHROMA).get();
        Item pattern = ModItems.DUST_SILKY.get();
        helper.setBlock(POS, ModBlocks.EQUINE_CRAFTER.get());
        EquineCrafterBlockEntity server = helper.getBlockEntity(POS, EquineCrafterBlockEntity.class);
        EquineCrafterBlockEntity client = new EquineCrafterBlockEntity(server.getBlockPos(), server.getBlockState());
        helper.useBlock(POS, EquineMagicTests.playerHolding(helper, new ItemStack(dust)));
        sync(helper, server, client);
        assertSlot(helper, client, EquineCrafterBlockEntity.DUST, dust, "the dust should show after it is placed");
        assertSlot(helper, client, EquineCrafterBlockEntity.PATTERN, null, "the pattern slot should still be empty");
        helper.useBlock(POS, EquineMagicTests.playerHolding(helper, new ItemStack(pattern)));
        sync(helper, server, client);
        assertSlot(helper, client, EquineCrafterBlockEntity.PATTERN, pattern, "the pattern should show after it is placed");
        helper.succeedWhen(() -> {
            helper.assertTrue(server.items().get(EquineCrafterBlockEntity.DUST).isEmpty(), "the chip should be made");
            sync(helper, server, client);
            assertSlot(helper, client, EquineCrafterBlockEntity.DUST, null, "the dust should vanish once the chip is made");
            assertSlot(helper, client, EquineCrafterBlockEntity.PATTERN, null, "the pattern should vanish once the chip is made");
        });
    }
}
