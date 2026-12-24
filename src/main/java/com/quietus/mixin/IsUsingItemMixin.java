package com.quietus.mixin;

import com.quietus.client.model.item.TridentHolderStoredItemModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.IsUsingItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Makes {@code minecraft:using_item} report true when rendering a trident held inside an actively used holder. */
@Mixin(IsUsingItem.class)
public abstract class IsUsingItemMixin {
    @Inject(method = "get", at = @At("HEAD"), cancellable = true)
    private void quietus$matchDelegatedHolderUse(
            ItemStack itemStack,
            @Nullable ClientLevel level,
            @Nullable LivingEntity owner,
            int seed,
            ItemDisplayContext displayContext,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (owner != null && TridentHolderStoredItemModel.isDelegatingUse(owner, itemStack)) {
            cir.setReturnValue(true);
        }
    }
}
