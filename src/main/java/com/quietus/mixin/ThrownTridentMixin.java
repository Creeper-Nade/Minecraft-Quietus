package com.quietus.mixin;

import com.quietus.entity.ChannelingTridentAccess;
import com.quietus.util.QuietusAttachments;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Prevents Loyalty tridents from being discarded by the void while their owner is alive and valid,
 * and syncs whether a thrown Channeling trident is still in flight (before landing on a block or entity)
 * via a NeoForge syncable data attachment.
 */
@Mixin(ThrownTrident.class)
public abstract class ThrownTridentMixin extends AbstractArrow implements ChannelingTridentAccess {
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

    @Inject(
            method = "<init>(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At("TAIL")
    )
    private void quietus$initChannelingFromEntity(Level level, LivingEntity owner, ItemStack tridentItem, CallbackInfo ci) {
        if (ChannelingTridentAccess.hasChanneling(tridentItem)) {
            this.setData(QuietusAttachments.CHANNELING_TRIDENT_ACTIVE, true);
        }
    }

    @Inject(
            method = "<init>(Lnet/minecraft/world/level/Level;DDDLnet/minecraft/world/item/ItemStack;)V",
            at = @At("TAIL")
    )
    private void quietus$initChannelingFromPos(Level level, double x, double y, double z, ItemStack tridentItem, CallbackInfo ci) {
        if (ChannelingTridentAccess.hasChanneling(tridentItem)) {
            this.setData(QuietusAttachments.CHANNELING_TRIDENT_ACTIVE, true);
        }
    }

    @Inject(method = "onHitEntity", at = @At("TAIL"))
    private void quietus$clearChannelingOnEntityHit(EntityHitResult hitResult, CallbackInfo ci) {
        if (this.getData(QuietusAttachments.CHANNELING_TRIDENT_ACTIVE)) {
            this.setData(QuietusAttachments.CHANNELING_TRIDENT_ACTIVE, false);
        }
    }

    @Inject(method = "hitBlockEnchantmentEffects", at = @At("TAIL"))
    private void quietus$clearChannelingOnBlockHit(ServerLevel level, BlockHitResult hitResult, ItemStack weapon, CallbackInfo ci) {
        if (this.getData(QuietusAttachments.CHANNELING_TRIDENT_ACTIVE)) {
            this.setData(QuietusAttachments.CHANNELING_TRIDENT_ACTIVE, false);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void quietus$readChannelingState(ValueInput input, CallbackInfo ci) {
        boolean active = ChannelingTridentAccess.hasChanneling(this.getPickupItemStackOrigin())
                && !this.dealtDamage
                && !this.isInGround();
        this.setData(QuietusAttachments.CHANNELING_TRIDENT_ACTIVE, active);
    }

    @Override
    public boolean quietus$isChannelingInFlight() {
        return this.getData(QuietusAttachments.CHANNELING_TRIDENT_ACTIVE)
                && !this.isInGround()
                && !this.isNoPhysics();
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
