package com.quietus.mixin;

import java.util.List;
import java.util.Optional;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Allows Riptide tridents to be thrown whenever the user cannot perform a Riptide spin attack. */
@Mixin(TridentItem.class)
public abstract class TridentItemMixin {
    @Unique
    private static boolean quietus$canUseRiptide(LivingEntity entity) {
        return entity.isInWaterOrRain() && !entity.isPassenger();
    }

    @WrapOperation(
            method = {"use", "releaseUsing"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getTridentSpinAttackStrength(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;)F"
            )
    )
    private float quietus$allowThrowWithoutRiptideConditions(
            ItemStack itemStack,
            LivingEntity entity,
            Operation<Float> original
    ) {
        return quietus$canUseRiptide(entity) ? original.call(itemStack, entity) : 0.0F;
    }

    @WrapOperation(
            method = "releaseUsing",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;pickHighestLevel(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/core/component/DataComponentType;)Ljava/util/Optional;"
            )
    )
    private Optional<Holder<SoundEvent>> quietus$useThrowSoundWhenNotRiptiding(
            ItemStack itemStack,
            DataComponentType<List<Holder<SoundEvent>>> componentType,
            Operation<Optional<Holder<SoundEvent>>> original,
            @Local(argsOnly = true) LivingEntity entity
    ) {
        if (!quietus$canUseRiptide(entity) && EnchantmentHelper.getTridentSpinAttackStrength(itemStack, entity) > 0.0F) {
            return Optional.empty();
        }
        return original.call(itemStack, componentType);
    }
}
