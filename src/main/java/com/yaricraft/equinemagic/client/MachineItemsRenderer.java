package com.yaricraft.equinemagic.client;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.yaricraft.equinemagic.blockentity.SpectralBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Shows the items a machine holds, turning slowly above it. The items come from the block
 * entity as the server last sent it, so they appear and vanish as players use the machine.
 */
public class MachineItemsRenderer<T extends SpectralBlockEntity> implements BlockEntityRenderer<T, MachineItemsRenderer.State> {
    private static final float ITEM_SCALE = 0.5F;
    private static final float DEGREES_PER_TICK = 2.0F;

    private final ItemModelResolver itemModelResolver;
    private final float height;

    /** @param height how far above the bottom of the block the items float */
    public MachineItemsRenderer(BlockEntityRendererProvider.Context context, float height) {
        this.itemModelResolver = context.itemModelResolver();
        this.height = height;
    }

    public static class State extends BlockEntityRenderState {
        public final List<ItemStackRenderState> items = new ArrayList<>();
        public float spin;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T machine, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(machine, state, partialTicks, cameraPosition, breakProgress);
        Level level = machine.getLevel();
        state.items.clear();
        int seed = (int) machine.getBlockPos().asLong();
        for (int slot = 0; slot < machine.items().size(); slot++) {
            ItemStackRenderState item = new ItemStackRenderState();
            itemModelResolver.updateForTopItem(item, machine.items().get(slot), ItemDisplayContext.FIXED, level, null, seed + slot);
            state.items.add(item);
        }
        if (level != null) {
            // The items float over the block, so light them from there: inside a solid machine it is dark.
            state.lightCoords = LightCoordsUtil.getLightCoords(level, machine.getBlockPos().above());
            state.spin = (level.getGameTime() % 360 + partialTicks) * DEGREES_PER_TICK;
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        int shown = 0;
        for (ItemStackRenderState item : state.items) if (!item.isEmpty()) shown++;
        int index = 0;
        for (ItemStackRenderState item : state.items) {
            if (item.isEmpty()) continue;
            // Several items sit side by side along x, centred on the block.
            float x = 0.5F + (index - (shown - 1) / 2.0F) * 0.45F;
            poseStack.pushPose();
            poseStack.translate(x, height, 0.5F);
            poseStack.rotateDegrees(Axis.YP, state.spin);
            poseStack.scale(ITEM_SCALE, ITEM_SCALE, ITEM_SCALE);
            item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
            index++;
        }
    }
}
