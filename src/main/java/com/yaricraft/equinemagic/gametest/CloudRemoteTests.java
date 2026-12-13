package com.yaricraft.equinemagic.gametest;

import com.yaricraft.equinemagic.enums.ESpectralChip;
import com.yaricraft.equinemagic.item.CloudRemoteItem;
import com.yaricraft.equinemagic.item.CloudRemoteUpgrades;
import com.yaricraft.equinemagic.player.EquineMagicPlayer;
import com.yaricraft.equinemagic.registry.ModBlocks;
import com.yaricraft.equinemagic.registry.ModDataComponents;
import com.yaricraft.equinemagic.registry.ModItems;
import com.yaricraft.equinemagic.world.CloudProtection;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DirectionalBlock;

/** Tests of the cloud remote and its upgrade chips. */
public final class CloudRemoteTests {
    private static final BlockPos START = new BlockPos(1, 1, 1);
    private static final BlockPos CLOUD = new BlockPos(5, 1, 5);

    private CloudRemoteTests() {}

    public static void init() {
        EquineMagicTests.add("remote_takes_upgrade_chips", 20, CloudRemoteTests::remoteTakesUpgradeChips);
        EquineMagicTests.add("remote_forgets_unless_it_has_memory", 20, CloudRemoteTests::remoteForgetsUnlessItHasMemory);
        EquineMagicTests.add("remote_range_grows_with_chips", 20, CloudRemoteTests::remoteRangeGrowsWithChips);
        EquineMagicTests.add("remote_crosses_dimensions_with_vortex_chip", 20, CloudRemoteTests::remoteCrossesDimensionsWithVortexChip);
        EquineMagicTests.add("dome_chip_protects_connected_cloud", 20, CloudRemoteTests::domeChipProtectsConnectedCloud);
        EquineMagicTests.add("protected_cloud_resists_other_players", 20, CloudRemoteTests::protectedCloudResistsOtherPlayers);
        EquineMagicTests.add("protected_cloud_survives_explosion", 20, CloudRemoteTests::protectedCloudSurvivesExplosion);
        EquineMagicTests.add("protected_cloud_stops_piston", 40, CloudRemoteTests::protectedCloudStopsPiston);
    }

    private static ItemStack chip(ESpectralChip chip, int count) {
        return new ItemStack(ModItems.CHIPS.get(chip).get(), count);
    }

    /** A player with full magic standing at {@link #START}, holding a new remote. */
    @SuppressWarnings("removal")
    private static ServerPlayer playerWithRemote(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        BlockPos start = helper.absolutePos(START);
        player.teleportTo(start.getX() + 0.5, start.getY(), start.getZ() + 0.5);
        EquineMagicPlayer.DEFAULT.withMagic(EquineMagicPlayer.MAX_MAGIC).set(player);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.CLOUD_REMOTE.get()));
        return player;
    }

    private static void useRemote(ServerPlayer player) {
        ItemStack remote = player.getMainHandItem();
        remote.getItem().use(player.level(), player, InteractionHand.MAIN_HAND);
    }

    private static void finish(GameTestHelper helper, ServerPlayer player) {
        player.level().getServer().getPlayerList().remove(player);
        helper.succeed();
    }

    /** Chips fit until the remote has its fill of each, and are only used up when they fit. */
    private static void remoteTakesUpgradeChips(GameTestHelper helper) {
        ItemStack remote = new ItemStack(ModItems.CLOUD_REMOTE.get());
        helper.assertValueEqual(CloudRemoteItem.range(remote), 64, "range with no chips");

        ItemStack area = chip(ESpectralChip.AREA, 5);
        for (int i = 1; i <= CloudRemoteUpgrades.MAX_RANGE_CHIPS; i++) {
            helper.assertTrue(CloudRemoteItem.applyUpgrade(remote, area), "area chip " + i + " should fit");
        }
        helper.assertTrue(!CloudRemoteItem.applyUpgrade(remote, area), "a fourth area chip should not fit");
        helper.assertValueEqual(area.getCount(), 2, "area chips left");
        helper.assertValueEqual(CloudRemoteItem.range(remote), 512, "range with three chips");

        ItemStack vortex = chip(ESpectralChip.VORTEX, 2);
        helper.assertTrue(CloudRemoteItem.applyUpgrade(remote, vortex), "a vortex chip should fit");
        helper.assertTrue(!CloudRemoteItem.applyUpgrade(remote, vortex), "a second vortex chip should not fit");
        helper.assertValueEqual(vortex.getCount(), 1, "vortex chips left");

        ItemStack silk = chip(ESpectralChip.SILK, 1);
        helper.assertTrue(!CloudRemoteItem.applyUpgrade(remote, silk), "a silk chip is not a remote upgrade");
        helper.assertValueEqual(silk.getCount(), 1, "silk chips left");

        helper.assertValueEqual(CloudRemoteItem.upgrades(remote), new CloudRemoteUpgrades(3, true, false, false), "upgrades fitted");
        helper.succeed();
    }

    /** A plain remote forgets its cloud once used; one with a target chip keeps it. */
    private static void remoteForgetsUnlessItHasMemory(GameTestHelper helper) {
        helper.setBlock(CLOUD, ModBlocks.CLOUDAVATOR.get());
        BlockPos cloud = helper.absolutePos(CLOUD);
        ServerPlayer player = playerWithRemote(helper);
        ItemStack remote = player.getMainHandItem();

        CloudRemoteItem.storeCloud(player, cloud);
        useRemote(player);
        helper.assertValueEqual(player.blockPosition(), cloud.above(), "player after returning to the cloud");
        helper.assertTrue(!remote.has(ModDataComponents.LAST_CLOUD), "a plain remote should forget its cloud");
        helper.assertValueEqual(EquineMagicPlayer.get(player).magic(), EquineMagicPlayer.MAX_MAGIC - CloudRemoteItem.MAGIC_COST, "magic after one return");

        helper.assertTrue(CloudRemoteItem.applyUpgrade(remote, chip(ESpectralChip.TARGET, 1)), "a target chip should fit");
        CloudRemoteItem.storeCloud(player, cloud);
        useRemote(player);
        helper.assertTrue(remote.has(ModDataComponents.LAST_CLOUD), "a remote with memory should keep its cloud");
        finish(helper, player);
    }

    /** A cloud 100 blocks off is out of a plain remote's reach and within reach after one area chip. */
    private static void remoteRangeGrowsWithChips(GameTestHelper helper) {
        ServerPlayer player = playerWithRemote(helper);
        ItemStack remote = player.getMainHandItem();
        BlockPos start = player.blockPosition();
        BlockPos cloud = start.offset(0, 100, 0);
        GlobalPos stored = GlobalPos.of(player.level().dimension(), cloud);

        remote.set(ModDataComponents.LAST_CLOUD, stored);
        useRemote(player);
        helper.assertValueEqual(player.blockPosition(), start, "player after an out-of-range use");
        helper.assertValueEqual(EquineMagicPlayer.get(player).magic(), EquineMagicPlayer.MAX_MAGIC, "magic after an out-of-range use");
        helper.assertValueEqual(remote.get(ModDataComponents.LAST_CLOUD), stored, "cloud after an out-of-range use");

        helper.assertTrue(CloudRemoteItem.applyUpgrade(remote, chip(ESpectralChip.AREA, 1)), "an area chip should fit");
        useRemote(player);
        helper.assertValueEqual(player.blockPosition(), cloud.above(), "player after an in-range use");
        finish(helper, player);
    }

    /** A cloud in the Nether cannot be reached from the Overworld without a vortex chip, and can with one. */
    private static void remoteCrossesDimensionsWithVortexChip(GameTestHelper helper) {
        ServerPlayer player = playerWithRemote(helper);
        ItemStack remote = player.getMainHandItem();
        BlockPos start = player.blockPosition();
        BlockPos cloud = new BlockPos(8, 200, 8);
        GlobalPos stored = GlobalPos.of(Level.NETHER, cloud);

        remote.set(ModDataComponents.LAST_CLOUD, stored);
        useRemote(player);
        helper.assertValueEqual(player.level().dimension(), helper.getLevel().dimension(), "dimension without a vortex chip");
        helper.assertValueEqual(player.blockPosition(), start, "player without a vortex chip");
        helper.assertValueEqual(EquineMagicPlayer.get(player).magic(), EquineMagicPlayer.MAX_MAGIC, "magic without a vortex chip");

        helper.assertTrue(CloudRemoteItem.applyUpgrade(remote, chip(ESpectralChip.VORTEX, 1)), "a vortex chip should fit");
        useRemote(player);
        helper.assertValueEqual(player.level().dimension(), Level.NETHER, "dimension with a vortex chip");
        helper.assertValueEqual(player.blockPosition(), cloud.above(), "player with a vortex chip");
        finish(helper, player);
    }

    /** A remote with a dome chip protects the cloud it holds, and only that one, for as long as it holds it. */
    private static void domeChipProtectsConnectedCloud(GameTestHelper helper) {
        BlockPos second = CLOUD.offset(-2, 0, 0);
        helper.setBlock(CLOUD, ModBlocks.CLOUDAVATOR.get());
        helper.setBlock(second, ModBlocks.CLOUDAVATOR.get());
        BlockPos cloud = helper.absolutePos(CLOUD);
        BlockPos other = helper.absolutePos(second);
        CloudProtection protection = CloudProtection.get(helper.getLevel());
        ServerPlayer player = playerWithRemote(helper);
        ItemStack remote = player.getMainHandItem();

        CloudRemoteItem.storeCloud(player, cloud);
        helper.assertTrue(!protection.isProtected(helper.getLevel(), cloud), "a plain remote should not protect its cloud");

        helper.assertTrue(CloudRemoteItem.applyUpgrade(remote, chip(ESpectralChip.DOME, 1)), "a dome chip should fit");
        CloudRemoteItem.storeCloud(player, cloud);
        helper.assertValueEqual(protection.owner(helper.getLevel(), cloud), player.getUUID(), "owner of the connected cloud");

        CloudRemoteItem.storeCloud(player, other);
        helper.assertTrue(!protection.isProtected(helper.getLevel(), cloud), "the cloud the remote left should be released");
        helper.assertValueEqual(protection.owner(helper.getLevel(), other), player.getUUID(), "owner of the newly connected cloud");

        useRemote(player);
        helper.assertTrue(!protection.isProtected(helper.getLevel(), other), "a cloud the remote has forgotten should be released");
        finish(helper, player);
    }

    /** Another player cannot break a protected cloud; its owner can, and that ends the protection. */
    @SuppressWarnings("removal")
    private static void protectedCloudResistsOtherPlayers(GameTestHelper helper) {
        helper.setBlock(CLOUD, ModBlocks.CLOUDAVATOR.get());
        BlockPos cloud = helper.absolutePos(CLOUD);
        CloudProtection protection = CloudProtection.get(helper.getLevel());
        ServerPlayer owner = playerWithRemote(helper);
        ServerPlayer stranger = helper.makeMockServerPlayerInLevel();
        protection.protect(cloud, owner.getUUID());

        stranger.gameMode.destroyBlock(cloud);
        helper.assertBlockPresent(ModBlocks.CLOUDAVATOR.get(), CLOUD);
        helper.assertTrue(protection.isProtected(helper.getLevel(), cloud), "the cloud should stay protected after a stranger tries to break it");

        owner.gameMode.destroyBlock(cloud);
        helper.assertBlockPresent(Blocks.AIR, CLOUD);
        helper.assertTrue(!protection.isProtected(helper.getLevel(), cloud), "breaking the cloud should end its protection");
        stranger.level().getServer().getPlayerList().remove(stranger);
        finish(helper, owner);
    }

    /** An explosion that destroys a plain cloudavator leaves a protected one beside it standing. */
    private static void protectedCloudSurvivesExplosion(GameTestHelper helper) {
        BlockPos guarded = new BlockPos(2, 1, 3);
        BlockPos plain = new BlockPos(4, 1, 3);
        helper.setBlock(guarded, ModBlocks.CLOUDAVATOR.get());
        helper.setBlock(plain, ModBlocks.CLOUDAVATOR.get());
        CloudProtection.get(helper.getLevel()).protect(helper.absolutePos(guarded), UUID.randomUUID());
        BlockPos centre = helper.absolutePos(new BlockPos(3, 1, 3));
        helper.getLevel().explode(null, centre.getX() + 0.5, centre.getY() + 0.5, centre.getZ() + 0.5, 4.0F, Level.ExplosionInteraction.TNT);
        helper.assertBlockPresent(ModBlocks.CLOUDAVATOR.get(), guarded);
        helper.assertBlockPresent(Blocks.AIR, plain);
        CloudProtection.get(helper.getLevel()).release(helper.absolutePos(guarded));
        helper.succeed();
    }

    /** A powered piston moves a plain cloudavator but not a protected one. */
    private static void protectedCloudStopsPiston(GameTestHelper helper) {
        // Two pistons facing east at x=2, each with a cloudavator in front and a redstone block behind.
        BlockPos guarded = new BlockPos(3, 1, 1);
        BlockPos plain = new BlockPos(3, 1, 5);
        helper.setBlock(guarded, ModBlocks.CLOUDAVATOR.get());
        helper.setBlock(plain, ModBlocks.CLOUDAVATOR.get());
        CloudProtection.get(helper.getLevel()).protect(helper.absolutePos(guarded), UUID.randomUUID());
        for (BlockPos cloud : new BlockPos[] {guarded, plain}) {
            helper.setBlock(cloud.west(), Blocks.PISTON.defaultBlockState().setValue(DirectionalBlock.FACING, helper.getAbsoluteDirection(Direction.EAST)));
            helper.setBlock(cloud.west(2), Blocks.REDSTONE_BLOCK);
        }
        helper.runAfterDelay(10, () -> {
            helper.assertBlockPresent(ModBlocks.CLOUDAVATOR.get(), plain.east());
            helper.assertBlockPresent(ModBlocks.CLOUDAVATOR.get(), guarded);
            helper.assertBlockPresent(Blocks.AIR, guarded.east());
            CloudProtection.get(helper.getLevel()).release(helper.absolutePos(guarded));
            helper.succeed();
        });
    }
}
