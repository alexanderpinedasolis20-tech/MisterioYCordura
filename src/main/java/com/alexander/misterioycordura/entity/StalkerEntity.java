package com.alexander.misterioycordura.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.monster.HuskEntity;
import net.minecraft.world.World;

public class StalkerEntity extends HuskEntity {
    public StalkerEntity(EntityType<? extends HuskEntity> type, World world) {
        super(type, world);
        this.xpReward = 12;
        this.setCanPickUpLoot(false);
    }

    public static net.minecraft.entity.ai.attributes.AttributeModifierMap.MutableAttribute createAttributes() {
        return HuskEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 42.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.31D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.35D);
    }
}
