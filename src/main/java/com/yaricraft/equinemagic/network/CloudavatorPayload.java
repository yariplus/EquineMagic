package com.yaricraft.equinemagic.network;

import com.yaricraft.equinemagic.EquineMagic;
import com.yaricraft.equinemagic.item.CloudRemoteItem;
import com.yaricraft.equinemagic.player.EquineMagicPlayer;
import com.yaricraft.equinemagic.registry.ModBlocks;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Sent by a client when its player jumps ({@code up}) or sneaks. If the player stands on a
 * cloudavator and has the magic, the server carries them to the next floor that way.
 */
public record CloudavatorPayload(boolean up) implements CustomPacketPayload {
    public static final Type<CloudavatorPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(EquineMagic.MODID, "cloudavator"));
    public static final StreamCodec<ByteBuf, CloudavatorPayload> STREAM_CODEC = ByteBufCodecs.BOOL.map(CloudavatorPayload::new, CloudavatorPayload::up);

    public static final int MAGIC_COST = 10;
    /** A floor needs more than this many clear blocks above it. */
    private static final int HEADROOM = 3;

    @Override
    public Type<CloudavatorPayload> type() {
        return TYPE;
    }

    public static void handle(CloudavatorPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;
        Level level = player.level();
        BlockPos standing = BlockPos.containing(player.getX(), player.getBoundingBox().minY - 1, player.getZ());
        boolean onCloud = level.getBlockState(standing).is(ModBlocks.CLOUDAVATOR.get()) || level.getBlockState(standing.below()).is(ModBlocks.CLOUDAVATOR.get());
        if (!onCloud || EquineMagicPlayer.get(player).magic() < MAGIC_COST) return;
        int floor = findFloor(level, standing, payload.up);
        if (floor == Integer.MIN_VALUE) return;
        EquineMagicPlayer.spendMagic(player, MAGIC_COST);
        CloudRemoteItem.storeCloud(player, standing);
        BlockPos floorPos = new BlockPos(standing.getX(), floor, standing.getZ());
        double offsetY = level.getBlockState(floorPos.above()).isAir() ? 0.0 : 0.5;
        player.teleportTo(floorPos.getX() + 0.5, floor + 1.015625 + offsetY, floorPos.getZ() + 0.5);
    }

    /**
     * Finds the solid block to land on in the column of {@code from}: going down, the first with
     * headroom over it; going up, the first with headroom over it that lies above {@code from}.
     * The headroom must be free of fluid, so a floor that is flooded with water or lava, or has
     * fluid within the space the rider would occupy, is passed over. Returns
     * {@link Integer#MIN_VALUE} if there is none.
     */
    public static int findFloor(Level level, BlockPos from, boolean up) {
        BlockPos.MutableBlockPos pos = from.mutable();
        int clear = 0;
        if (up) {
            int lastSolid = Integer.MIN_VALUE;
            for (int y = from.getY() + 1; y <= level.getMaxY(); y++) {
                BlockState state = level.getBlockState(pos.setY(y));
                if (state.isSolidRender()) {
                    clear = 0;
                    lastSolid = y;
                } else if (!state.getFluidState().isEmpty()) {
                    clear = 0;
                    lastSolid = Integer.MIN_VALUE;
                } else {
                    clear++;
                    if (clear > HEADROOM && lastSolid != Integer.MIN_VALUE) return lastSolid;
                }
            }
        } else {
            for (int y = from.getY() - 1; y > level.getMinY(); y--) {
                BlockState state = level.getBlockState(pos.setY(y));
                if (state.isSolidRender()) {
                    if (clear > HEADROOM) return y;
                    clear = 0;
                } else if (!state.getFluidState().isEmpty()) {
                    clear = 0;
                } else {
                    clear++;
                }
            }
        }
        return Integer.MIN_VALUE;
    }
}
