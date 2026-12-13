package com.yaricraft.equinemagic.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;

import com.yaricraft.equinemagic.EquineMagic;
import com.yaricraft.equinemagic.enums.EEquineFoci;
import com.yaricraft.equinemagic.enums.Foci;
import com.yaricraft.equinemagic.network.CloudavatorPayload;
import com.yaricraft.equinemagic.player.EquineMagicPlayer;
import com.yaricraft.equinemagic.registry.ModBlockEntities;
import com.yaricraft.equinemagic.registry.ModBlocks;
import com.yaricraft.equinemagic.registry.ModDataComponents;
import com.yaricraft.equinemagic.registry.ModEntities;
import com.yaricraft.equinemagic.registry.ModFluids;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.entity.BatRenderer;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Input;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.minecraft.client.color.block.BlockTintSources;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@Mod(value = EquineMagic.MODID, dist = Dist.CLIENT)
public class EquineMagicClient {
    private static final int LEAF_TINT = -12012264;
    private static final Identifier HUD_TEXTURE = Identifier.fromNamespaceAndPath(EquineMagic.MODID, "textures/gui/em_bar.png");
    private static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(EquineMagic.MODID, "equinemagic"));
    private static final KeyMapping HUD_TOGGLE = new KeyMapping("key.equinemagic.hud_toggle", InputConstants.KEY_O, KEY_CATEGORY);

    private static boolean hudVisible = true;
    private static boolean wasJumping;
    private static boolean wasSneaking;

    public EquineMagicClient(IEventBus modBus) {
        modBus.addListener(RegisterColorHandlersEvent.BlockTintSources.class, event -> event.register(
                List.of(BlockTintSources.constant(LEAF_TINT)), ModBlocks.EQUINE_LEAVES.get()));
        modBus.addListener(RegisterKeyMappingsEvent.class, event -> event.register(HUD_TOGGLE));
        modBus.addListener(RegisterGuiLayersEvent.class, event -> event.registerAbove(VanillaGuiLayers.HOTBAR,
                Identifier.fromNamespaceAndPath(EquineMagic.MODID, "magic_bars"), EquineMagicClient::renderHud));
        modBus.addListener(EntityRenderersEvent.RegisterRenderers.class, event -> {
            event.registerBlockEntityRenderer(ModBlockEntities.SPECTRAL_CAULDRON.get(), context -> new MachineItemsRenderer<>(context, 0.85F));
            event.registerBlockEntityRenderer(ModBlockEntities.EQUINE_CRAFTER.get(), context -> new MachineItemsRenderer<>(context, 1.3F));
            event.registerEntityRenderer(ModEntities.CHANGELING.get(), SkeletonRenderer::new);
            event.registerEntityRenderer(ModEntities.EQUINE_AURA.get(), BatRenderer::new);
            event.registerEntityRenderer(ModEntities.AURA_BOLT.get(), context -> new ThrownItemRenderer<>(context, 0.75F, true));
        });
        modBus.addListener(RegisterFluidModelsEvent.class, event -> event.register(new FluidModel.Unbaked(
                new Material(Identifier.fromNamespaceAndPath(EquineMagic.MODID, "block/spectra_slurry_still")),
                new Material(Identifier.fromNamespaceAndPath(EquineMagic.MODID, "block/spectra_slurry_flowing")),
                null, null), ModFluids.SPECTRA_SLURRY, ModFluids.FLOWING_SPECTRA_SLURRY));

        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> clientTick());
        NeoForge.EVENT_BUS.addListener(EquineMagicClient::addTooltip);
    }

    /** The magic, chaos and darkness bars in the bottom left corner, with the player's focus named above them. */
    private static void renderHud(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!hudVisible || minecraft.player == null) return;
        EquineMagicPlayer data = EquineMagicPlayer.get(minecraft.player);
        int top = graphics.guiHeight() - 50;
        graphics.blit(RenderPipelines.GUI_TEXTURED, HUD_TEXTURE, 0, top, 0, 0, 100, 50, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, HUD_TEXTURE, 47, top + 30, 100, 0, 1 + data.magic(), 4, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, HUD_TEXTURE, 47, top + 35, 100, 4, 1 + data.chaos(), 4, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, HUD_TEXTURE, 47, top + 40, 100, 8, 1 + data.darkness() / 50, 4, 256, 256);
        graphics.text(minecraft.font, data.focus().displayName(), 4, top - minecraft.font.lineHeight - 1, 0xFFFFFFFF, true);
    }

    private static void clientTick() {
        while (HUD_TOGGLE.consumeClick()) hudVisible = !hudVisible;

        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        Input input = player.input.keyPresses;
        boolean up = input.jump() && !wasJumping;
        boolean down = input.shift() && !wasSneaking;
        wasJumping = input.jump();
        wasSneaking = input.shift();
        if ((up || down) && onCloudavator(player)) ClientPacketDistributor.sendToServer(new CloudavatorPayload(up));
    }

    private static boolean onCloudavator(LocalPlayer player) {
        BlockPos standing = BlockPos.containing(player.getX(), player.getBoundingBox().minY - 1, player.getZ());
        return player.level().getBlockState(standing).is(ModBlocks.CLOUDAVATOR.get()) || player.level().getBlockState(standing.below()).is(ModBlocks.CLOUDAVATOR.get());
    }

    private static void addTooltip(ItemTooltipEvent event) {
        EEquineFoci focus = Foci.of(event.getItemStack().getItem());
        if (focus != null) {
            event.getToolTip().add(Math.min(1, event.getToolTip().size()),
                    Component.translatable("tooltip.equinemagic.focus", focus.displayName()).withStyle(ChatFormatting.GRAY));
        }
        Integer spectra = event.getItemStack().get(ModDataComponents.STORED_SPECTRA);
        if (spectra != null && spectra > 0) {
            event.getToolTip().add(Component.translatable("tooltip.equinemagic.stored_spectra", spectra).withStyle(ChatFormatting.GRAY));
        }
    }
}
