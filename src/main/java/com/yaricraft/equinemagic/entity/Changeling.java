package com.yaricraft.equinemagic.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.phys.Vec3;

/** A skeleton-like monster of the plains that throws small fireballs instead of shooting arrows. */
public class Changeling extends Skeleton {
    public Changeling(EntityType<? extends Changeling> type, Level level) {
        super(type, level);
    }

    @Override
    public void performRangedAttack(LivingEntity target, float power) {
        double spread = Math.sqrt(Math.sqrt(distanceToSqr(target))) * 0.5;
        Vec3 direction = new Vec3(
                target.getX() - getX() + random.nextGaussian() * spread,
                target.getY(0.5) - getY(0.5),
                target.getZ() - getZ() + random.nextGaussian() * spread);
        level().levelEvent(null, LevelEvent.SOUND_BLAZE_FIREBALL, blockPosition(), 0);
        SmallFireball fireball = new SmallFireball(level(), this, direction.normalize());
        fireball.setPos(getX(), getY(0.5) + 0.5, getZ());
        level().addFreshEntity(fireball);
    }
}
