package com.yaricraft.equinemagic.gametest;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

import com.yaricraft.equinemagic.EquineMagic;
import com.yaricraft.equinemagic.block.BellOfFateBlock;
import com.yaricraft.equinemagic.blockentity.SpectralCauldronBlockEntity;
import com.yaricraft.equinemagic.enums.EEquineDust;
import com.yaricraft.equinemagic.enums.ESpectralChip;
import com.yaricraft.equinemagic.network.CloudavatorPayload;
import com.yaricraft.equinemagic.player.EquineMagicPlayer;
import com.yaricraft.equinemagic.registry.ModBlocks;
import com.yaricraft.equinemagic.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * In-game tests, run headless by {@code ./gradlew runGameTestServer}. Each runs in its own copy
 * of the empty 7x14x7 {@code equinemagic:test_room} structure.
 */
public final class EquineMagicTests {
    private static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS = DeferredRegister.create(Registries.TEST_FUNCTION, EquineMagic.MODID);
    private static final Identifier ROOM = id("test_room");
    private static final Map<String, Integer> TESTS = new LinkedHashMap<>();

    static {
        add("cauldron_purifies_dust", 140, EquineMagicTests::cauldronPurifiesDust);
        add("crafter_fabricates_chip", 40, EquineMagicTests::crafterFabricatesChip);
        add("bell_darkens_ringer", 20, EquineMagicTests::bellDarkensRinger);
        add("cloudavator_finds_floors", 20, EquineMagicTests::cloudavatorFindsFloors);
        add("cloudavator_skips_lava_below", 20, EquineMagicTests::cloudavatorSkipsLavaBelow);
        add("cloudavator_skips_lava_above", 20, EquineMagicTests::cloudavatorSkipsLavaAbove);
    }

    private EquineMagicTests() {}

    public static void register(IEventBus modBus) {
        FUNCTIONS.register(modBus);
        modBus.addListener(RegisterGameTestsEvent.class, event -> {
            Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(id("default"));
            TESTS.forEach((name, maxTicks) -> event.registerTest(id(name), new FunctionGameTestInstance(
                    ResourceKey.create(Registries.TEST_FUNCTION, id(name)), new TestData<>(environment, ROOM, maxTicks, 0, true))));
        });
    }

    private static void add(String name, int maxTicks, Consumer<GameTestHelper> test) {
        TESTS.put(name, maxTicks);
        FUNCTIONS.register(name, () -> test);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(EquineMagic.MODID, path);
    }

    private static Player playerHolding(GameTestHelper helper, ItemStack stack) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        return player;
    }

    /** One spectra dust in the cauldron becomes 250 mB of slurry after its cook time. */
    private static void cauldronPurifiesDust(GameTestHelper helper) {
        BlockPos pos = new BlockPos(3, 1, 3);
        helper.setBlock(pos, ModBlocks.SPECTRAL_CAULDRON.get());
        helper.useBlock(pos, playerHolding(helper, new ItemStack(ModItems.DUSTS.get(EEquineDust.DIRTY_SPECTRA).get())));
        SpectralCauldronBlockEntity cauldron = helper.getBlockEntity(pos, SpectralCauldronBlockEntity.class);
        helper.assertValueEqual(cauldron.items().get(0).getCount(), 1, "dust in the cauldron");
        helper.assertValueEqual(cauldron.spectra(), 0, "slurry before cooking");
        helper.succeedWhen(() -> {
            helper.assertValueEqual(cauldron.spectra(), SpectralCauldronBlockEntity.SLURRY_PER_DUST, "slurry after cooking");
            helper.assertTrue(cauldron.items().get(0).isEmpty(), "the dust should be used up");
        });
    }

    /** Chroma dust and a silky dust pattern come out of the fabricator as a silk chip. */
    private static void crafterFabricatesChip(GameTestHelper helper) {
        BlockPos pos = new BlockPos(3, 1, 3);
        helper.setBlock(pos, ModBlocks.EQUINE_CRAFTER.get());
        helper.useBlock(pos, playerHolding(helper, new ItemStack(ModItems.DUSTS.get(EEquineDust.CHROMA).get())));
        helper.useBlock(pos, playerHolding(helper, new ItemStack(ModItems.DUST_SILKY.get())));
        helper.succeedWhen(() -> helper.assertItemEntityPresent(ModItems.CHIPS.get(ESpectralChip.SILK).get(), pos.above(), 2.0));
    }

    /** Ringing the bell costs the ringer darkness. */
    private static void bellDarkensRinger(GameTestHelper helper) {
        BlockPos pos = new BlockPos(3, 1, 3);
        helper.setBlock(pos, ModBlocks.EQUINE_BELL.get());
        Player player = playerHolding(helper, ItemStack.EMPTY);
        helper.useBlock(pos, player);
        helper.assertValueEqual(EquineMagicPlayer.get(player).darkness(), BellOfFateBlock.DARKNESS_PER_RING, "darkness after one ring");
        helper.succeed();
    }

    /** A cloudavator sends its rider to the next floor with headroom, in either direction. */
    private static void cloudavatorFindsFloors(GameTestHelper helper) {
        BlockPos lower = new BlockPos(3, 1, 3);
        BlockPos upper = new BlockPos(3, 6, 3);
        helper.setBlock(lower, ModBlocks.CLOUDAVATOR.get());
        helper.setBlock(upper, Blocks.STONE);
        int up = CloudavatorPayload.findFloor(helper.getLevel(), helper.absolutePos(lower), true);
        helper.assertValueEqual(up, helper.absolutePos(upper).getY(), "floor above");
        int down = CloudavatorPayload.findFloor(helper.getLevel(), helper.absolutePos(upper), false);
        helper.assertValueEqual(down, helper.absolutePos(lower).getY(), "floor below");
        helper.succeed();
    }

    /** Builds a one-block basin at {@code floor} holding a lava source, so the lava cannot flow. */
    private static void lavaPool(GameTestHelper helper, BlockPos floor) {
        helper.setBlock(floor, Blocks.STONE);
        for (Direction side : Direction.Plane.HORIZONTAL) helper.setBlock(floor.above().relative(side), Blocks.GLASS);
        helper.setBlock(floor.above(), Blocks.LAVA);
    }

    /** Going down, a floor covered by lava is passed over for the dry floor beneath it. */
    private static void cloudavatorSkipsLavaBelow(GameTestHelper helper) {
        BlockPos cloud = new BlockPos(3, 13, 3);
        BlockPos flooded = new BlockPos(3, 7, 3);
        BlockPos dry = new BlockPos(3, 2, 3);
        helper.setBlock(cloud, ModBlocks.CLOUDAVATOR.get());
        lavaPool(helper, flooded);
        helper.setBlock(dry, Blocks.STONE);
        helper.assertValueEqual(helper.getLevel().getFluidState(helper.absolutePos(flooded.above())).is(FluidTags.LAVA), true, "lava on the flooded floor");
        int down = CloudavatorPayload.findFloor(helper.getLevel(), helper.absolutePos(cloud), false);
        helper.assertValueEqual(down, helper.absolutePos(dry).getY(), "floor below");
        helper.succeed();
    }

    /** Going up, a floor covered by lava is passed over for the dry floor above it. */
    private static void cloudavatorSkipsLavaAbove(GameTestHelper helper) {
        BlockPos cloud = new BlockPos(3, 0, 3);
        BlockPos flooded = new BlockPos(3, 2, 3);
        BlockPos dry = new BlockPos(3, 9, 3);
        helper.setBlock(cloud, ModBlocks.CLOUDAVATOR.get());
        lavaPool(helper, flooded);
        helper.setBlock(dry, Blocks.STONE);
        int up = CloudavatorPayload.findFloor(helper.getLevel(), helper.absolutePos(cloud), true);
        helper.assertValueEqual(up, helper.absolutePos(dry).getY(), "floor above");
        helper.succeed();
    }
}
