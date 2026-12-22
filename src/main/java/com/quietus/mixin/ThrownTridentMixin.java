package com.quietus.mixin;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** Prevents Loyalty tridents from being discarded by the void while their owner is alive and valid, returning them instead. */
@Mixin(ThrownTrident.class)
public abstract class ThrownTridentMixin extends AbstractArrow {
    @Shadow
    @Final
    private static EntityDataAccessor<Byte> ID_LOYALTY;

    @Shadow
    private boolean dealtDamage;

    @Shadow
    private boolean isAcceptibleReturnOwner() {
        throw new AssertionError();
    }

    protected ThrownTridentMixin(EntityType<? extends AbstractArrow> type, Level level) {
        super(type, level);
    }

    @Override
    protected void onBelowWorld() {
        if (this.entityData.get(ID_LOYALTY) > 0 && this.isAcceptibleReturnOwner()) {
            this.dealtDamage = true;
            this.setNoPhysics(true);
            return;
        }
        super.onBelowWorld();
    }
}
