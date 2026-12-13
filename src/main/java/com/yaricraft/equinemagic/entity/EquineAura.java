package com.yaricraft.equinemagic.entity;

import com.yaricraft.equinemagic.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.phys.Vec3;

/** A summoned, smoking bat-like spirit. Alicorn dust commands nearby auras to fire bolts at a block. */
public class EquineAura extends Bat {
    public EquineAura(EntityType<? extends EquineAura> type, Level level) {
        super(type, level);
    }

    /** Fires a mining bolt from the aura towards {@code target}. */
    public void shoot(Vec3 target) {
        Vec3 from = new Vec3(getX(), getY(0.5), getZ());
        level().levelEvent(null, LevelEvent.SOUND_BLAZE_FIREBALL, blockPosition(), 0);
        AuraBolt bolt = new AuraBolt(ModEntities.AURA_BOLT.get(), level());
        bolt.setOwner(this);
        bolt.setPos(from);
        bolt.shootAt(target.subtract(from));
        level().addFreshEntity(bolt);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            level().addParticle(ParticleTypes.SMOKE, getX(), getY() + 0.5, getZ(), 0.0, 0.0, 0.0);
        }
    }
}
