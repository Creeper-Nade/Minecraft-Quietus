package com.quietus.data.ItemModelProperties;

import com.mojang.serialization.MapCodec;
import com.quietus.item.QuietusComponents;
import com.quietus.item.component.TridentHolderContents;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** True when a trident holder currently has a trident inside ({@code present == true}). */
public record TridentHolderActive() implements ConditionalItemModelProperty {
    public static final MapCodec<TridentHolderActive> MAP_CODEC = MapCodec.unit(new TridentHolderActive());

    @Override
    public boolean get(
            ItemStack stack,
            @Nullable ClientLevel level,
            @Nullable LivingEntity entity,
            int seed,
            ItemDisplayContext displayContext
    ) {
        TridentHolderContents contents = stack.get(QuietusComponents.TRIDENT_HOLDER_CONTENTS.get());
        return contents != null && contents.hasPresentTrident();
    }

    @Override
    public MapCodec<TridentHolderActive> type() {
        return MAP_CODEC;
    }
}
