package com.yaricraft.equinemagic.registry;

import com.yaricraft.equinemagic.EquineMagic;
import com.yaricraft.equinemagic.block.BellOfFateBlock;
import com.yaricraft.equinemagic.block.EquineCrafterBlock;
import com.yaricraft.equinemagic.block.EquineStatueBlock;
import com.yaricraft.equinemagic.block.ModShapes;
import com.yaricraft.equinemagic.block.ShapedBlock;
import com.yaricraft.equinemagic.block.SpectralCannonBlock;
import com.yaricraft.equinemagic.block.SpectralCauldronBlock;
import com.yaricraft.equinemagic.block.SpectralMinerBlock;
import com.yaricraft.equinemagic.enums.EEquineGem;
import com.yaricraft.equinemagic.enums.EEquineOre;
import com.yaricraft.equinemagic.item.AnchoredBlockItem;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.sounds.AmbientLeavesBlockSoundPlayer;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EquineMagic.MODID);

    public static final int DECOR_VARIANTS = 16;

    public static final DeferredBlock<RotatedPillarBlock> EQUINE_LOG = register("equine_log", RotatedPillarBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava());
    public static final DeferredBlock<LeavesBlock> EQUINE_LEAVES = register("equine_leaves", p -> new LeavesBlock(AmbientLeavesBlockSoundPlayer.noAmbientSound(), p),
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).strength(0.2F).randomTicks().sound(SoundType.GRASS).noOcclusion()
                    .isValidSpawn((s, l, p, t) -> false).isSuffocating((s, l, p) -> false)
                    .ignitedByLava().pushReaction(PushReaction.POPPED).isRedstoneConductor((s, l, p) -> false));

    public static final Map<EEquineOre, DeferredBlock<Block>> ORES = new EnumMap<>(EEquineOre.class);
    public static final Map<EEquineGem, DeferredBlock<Block>> COMPRESSED = new EnumMap<>(EEquineGem.class);
    public static final List<DeferredBlock<Block>> DECOR = new ArrayList<>();

    static {
        for (EEquineOre ore : EEquineOre.values()) {
            ORES.put(ore, register("equine_ore_" + ore.getSerializedName(), Block::new, ModBlocks::metal));
        }
        for (EEquineGem gem : EEquineGem.values()) {
            COMPRESSED.put(gem, register("block_" + gem.getSerializedName(), Block::new, ModBlocks::metal));
        }
        for (int i = 0; i < DECOR_VARIANTS; i++) {
            DECOR.add(register("block_decor_" + i, Block::new,
                    () -> BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).strength(1.5F, 6.0F)));
        }
    }

    public static final DeferredBlock<BellOfFateBlock> EQUINE_BELL = register("equine_bell", BellOfFateBlock::new, () -> machine().noOcclusion());
    public static final DeferredBlock<EquineStatueBlock> EQUINE_STATUE = register("equine_statue", EquineStatueBlock::new, () -> machine().noOcclusion());
    public static final DeferredBlock<EquineCrafterBlock> EQUINE_CRAFTER = register("equine_crafter", EquineCrafterBlock::new, ModBlocks::machine);
    public static final DeferredBlock<Block> EQUINE_TNT = register("equine_tnt", Block::new, ModBlocks::machine);
    public static final DeferredBlock<SpectralCauldronBlock> SPECTRAL_CAULDRON = register("spectral_cauldron", SpectralCauldronBlock::new, () -> machine().noOcclusion());
    public static final DeferredBlock<SpectralMinerBlock> SPECTRAL_MINER = register("spectral_miner", SpectralMinerBlock::new, ModBlocks::machine);
    public static final DeferredBlock<SpectralCannonBlock> SPECTRAL_CANNON = register("spectral_cannon", SpectralCannonBlock::new, ModBlocks::machine);
    public static final DeferredBlock<Block> CLOUDAVATOR = register("cloudavator", Block::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(2.0F).sound(SoundType.WOOL));
    public static final DeferredBlock<ShapedBlock> PEDESTAL = register("pedestal", p -> new ShapedBlock(p, ModShapes.PEDESTAL), ModBlocks::machine);

    private static BlockBehaviour.Properties metal() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F).requiresCorrectToolForDrops();
    }

    private static BlockBehaviour.Properties machine() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.0F).sound(SoundType.METAL);
    }

    /** Registers a block together with the item that places it. */
    private static <B extends Block> DeferredBlock<B> register(String name, Function<BlockBehaviour.Properties, B> factory, Supplier<BlockBehaviour.Properties> properties) {
        DeferredBlock<B> block = BLOCKS.registerBlock(name, factory, properties);
        ModItems.ITEMS.registerItem(name, p -> new AnchoredBlockItem(block.get(), p), p -> p.useBlockDescriptionPrefix());
        return block;
    }

    private ModBlocks() {}
}
