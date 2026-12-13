package com.yaricraft.equinemagic.registry;

import com.yaricraft.equinemagic.EquineMagic;
import com.yaricraft.equinemagic.entity.AuraBolt;
import com.yaricraft.equinemagic.entity.Changeling;
import com.yaricraft.equinemagic.entity.EquineAura;
import java.util.function.Supplier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities(EquineMagic.MODID);

    public static final Supplier<EntityType<Changeling>> CHANGELING = ENTITIES.registerEntityType("changeling", Changeling::new, MobCategory.MONSTER,
            b -> b.sized(0.6F, 1.99F).eyeHeight(1.74F).clientTrackingRange(8).notInPeaceful());
    public static final Supplier<EntityType<EquineAura>> EQUINE_AURA = ENTITIES.registerEntityType("equine_aura", EquineAura::new, MobCategory.AMBIENT,
            b -> b.sized(0.5F, 0.9F).eyeHeight(0.45F).clientTrackingRange(5));
    public static final Supplier<EntityType<AuraBolt>> AURA_BOLT = ENTITIES.registerEntityType("aura_bolt", AuraBolt::new, MobCategory.MISC,
            b -> b.sized(0.3125F, 0.3125F).clientTrackingRange(4).updateInterval(10));

    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(CHANGELING.get(), AbstractSkeleton.createAttributes().build());
        event.put(EQUINE_AURA.get(), Bat.createAttributes().build());
    }

    public static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(CHANGELING.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private ModEntities() {}
}
