package com.quietus.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.quietus.item.TridentHolderItem;
import com.quietus.tags.QuietusTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Applies weapon knockback enchantments to player/mob-thrown tridents and intercepts trident projectile pickups into bonded holders. */
@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin {
    @Shadow
    public AbstractArrow.Pickup pickup;

    @Shadow
    public abstract @Nullable ItemStack getWeaponItem();

    @Shadow
    protected abstract ItemStack getPickupItem();

    @Inject(method = "tryPickup", at = @At("HEAD"), cancellable = true)
    private void quietus$tryPickupIntoTridentHolder(Player player, CallbackInfoReturnable<Boolean> cir) {
        AbstractArrow self = (AbstractArrow) (Object) this;
        if (!self.is(QuietusTags.Entity.TRIDENT_PROJECTILES)) {
            return;
        }
        boolean canPickUpNormally = this.pickup == AbstractArrow.Pickup.ALLOWED
                || (this.pickup == AbstractArrow.Pickup.CREATIVE_ONLY && player.hasInfiniteMaterials());
        if (!canPickUpNormally) {
            return;
        }
        if (TridentHolderItem.tryInsertPickedUpTrident(player, this.getPickupItem())) {
            cir.setReturnValue(true);
        }
    }

    @ModifyExpressionValue(
            method = "doKnockback",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/entity/projectile/arrow/AbstractArrow;firedFromWeapon:Lnet/minecraft/world/item/ItemStack;",
                    opcode = Opcodes.GETFIELD
            )
    )
    private @Nullable ItemStack quietus$useTridentWeaponForKnockback(@Nullable ItemStack original) {
        if (original == null && (Object) this instanceof ThrownTrident) {
            return this.getWeaponItem();
        }
        return original;
    }
}
