package com.yaricraft.equinemagic;

import com.yaricraft.equinemagic.gametest.CloudRemoteTests;
import com.yaricraft.equinemagic.gametest.EquineMagicTests;
import com.yaricraft.equinemagic.gametest.MachineSyncTests;
import com.yaricraft.equinemagic.handler.CloudAnchorHandler;
import com.yaricraft.equinemagic.handler.CloudProtectionHandler;
import com.yaricraft.equinemagic.handler.DropHandler;
import com.yaricraft.equinemagic.handler.PlayerHandler;
import com.yaricraft.equinemagic.network.CloudavatorPayload;
import com.yaricraft.equinemagic.registry.ModAttachments;
import com.yaricraft.equinemagic.registry.ModBlockEntities;
import com.yaricraft.equinemagic.registry.ModBlocks;
import com.yaricraft.equinemagic.registry.ModDataComponents;
import com.yaricraft.equinemagic.registry.ModEntities;
import com.yaricraft.equinemagic.registry.ModFluids;
import com.yaricraft.equinemagic.registry.ModItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(EquineMagic.MODID)
public class EquineMagic {
    public static final String MODID = "equinemagic";

    public EquineMagic(IEventBus modBus) {
        ModBlocks.BLOCKS.register(modBus);
        com.yaricraft.equinemagic.gametest.ShapedBlockTests.init();
        ModItems.ITEMS.register(modBus);
        CloudRemoteTests.init();
        ModItems.TABS.register(modBus);
        ModFluids.FLUID_TYPES.register(modBus);
        ModFluids.FLUIDS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        MachineSyncTests.init();
        ModEntities.ENTITIES.register(modBus);
        ModAttachments.ATTACHMENTS.register(modBus);
        com.yaricraft.equinemagic.gametest.FocusTests.init();
        ModDataComponents.COMPONENTS.register(modBus);
        EquineMagicTests.register(modBus);

        modBus.addListener(ModBlockEntities::registerCapabilities);
        modBus.addListener(ModEntities::registerAttributes);
        modBus.addListener(ModEntities::registerSpawnPlacements);
        modBus.addListener(RegisterPayloadHandlersEvent.class, event -> event.registrar("1")
                .playToServer(CloudavatorPayload.TYPE, CloudavatorPayload.STREAM_CODEC, CloudavatorPayload::handle));

        NeoForge.EVENT_BUS.register(DropHandler.class);
        NeoForge.EVENT_BUS.register(PlayerHandler.class);
        NeoForge.EVENT_BUS.register(CloudProtectionHandler.class);
        NeoForge.EVENT_BUS.register(CloudAnchorHandler.class);
    }
}
