package com.quietus.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Applies weapon knockback enchantments to player/mob-thrown tridents, whose firedFromWeapon is null. */
@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin {
    @Shadow
    public abstract @Nullable ItemStack getWeaponItem();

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
