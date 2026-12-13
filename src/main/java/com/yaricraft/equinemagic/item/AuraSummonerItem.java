package com.yaricraft.equinemagic.item;

import com.yaricraft.equinemagic.entity.EquineAura;
import com.yaricraft.equinemagic.registry.ModEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Used up to summon one to three equine auras around the player. */
public class AuraSummonerItem extends Item {
    private static final int RANGE = 3;

    public AuraSummonerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level instanceof ServerLevel serverLevel) {
            RandomSource random = level.getRandom();
            int count = 1 + random.nextInt(3);
            for (int i = 0; i < count; i++) {
                EquineAura aura = ModEntities.EQUINE_AURA.get().create(serverLevel, EntitySpawnReason.MOB_SUMMONED);
                if (aura == null) continue;
                aura.setPos(player.getX() + random.nextInt(1 + RANGE + RANGE) - RANGE,
                        player.getY() + random.nextInt(1 + RANGE) + 1,
                        player.getZ() + random.nextInt(1 + RANGE + RANGE) - RANGE);
                serverLevel.addFreshEntity(aura);
            }
            player.getItemInHand(hand).consume(1, player);
        }
        return InteractionResult.SUCCESS;
    }
}
