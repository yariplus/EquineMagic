package com.yaricraft.equinemagic.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * An aura's bolt. It breaks the block it hits and drops it, sparing fluids, unbreakable blocks
 * and blocks with a block entity, and deals 5 damage to an entity without setting it alight.
 */
public class AuraBolt extends SmallFireball {
    public AuraBolt(EntityType<? extends AuraBolt> type, Level level) {
        super(type, level);
    }

    /** Sends the bolt off in {@code direction}. */
    public void shootAt(Vec3 direction) {
        Vec3 unit = direction.normalize();
        setDeltaMovement(unit.scale(accelerationPower));
        setYRot((float) (Math.atan2(unit.x, unit.z) * 180.0 / Math.PI));
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        if (level() instanceof ServerLevel serverLevel) {
            Entity target = hit.getEntity();
            target.hurtServer(serverLevel, damageSources().fireball(this, getOwner()), 5.0F);
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        if (!(level() instanceof ServerLevel serverLevel)) return;
        BlockPos pos = hit.getBlockPos();
        BlockState state = serverLevel.getBlockState(pos);
        if (state.isAir() || state.getBlock() instanceof LiquidBlock || state.getDestroySpeed(serverLevel, pos) < 0 || serverLevel.getBlockEntity(pos) != null) return;
        serverLevel.destroyBlock(pos, true, getOwner());
    }
}
