package com.quietus.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;

/**
 * Lightning bolt variant spawned by the Channeling enchantment.
 * Behavior differences (reduced sound radius, no fire blocks, no sky flash, and no item destruction)
 * are applied in {@link com.quietus.mixin.LightningBoltMixin}.
 */
public class ChannelingLightningBolt extends LightningBolt {
    public ChannelingLightningBolt(EntityType<? extends ChannelingLightningBolt> type, Level level) {
        super(type, level);
    }
}
