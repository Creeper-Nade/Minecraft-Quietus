package com.quietus.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;

/**
 * Stores the trident bonded to a {@code quietus:trident_holder} item.
 * {@code present} is {@code true} while the trident is stored inside the holder
 * and {@code false} while the bonded trident is thrown.
 * {@code holderComponents} preserves the holder's original {@code attribute_modifiers}
 * and {@code enchantments} components while overridden by a stored trident.
 */
public record TridentHolderContents(
        boolean present,
        ItemStackTemplate trident,
        DataComponentPatch holderComponents
) {
    public static final Codec<TridentHolderContents> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.BOOL.fieldOf("present").forGetter(TridentHolderContents::present),
                    ItemStackTemplate.CODEC.fieldOf("trident").forGetter(TridentHolderContents::trident),
                    DataComponentPatch.CODEC.optionalFieldOf("holder_components", DataComponentPatch.EMPTY)
                            .forGetter(TridentHolderContents::holderComponents)
            ).apply(instance, TridentHolderContents::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, TridentHolderContents> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, TridentHolderContents::present,
            ItemStackTemplate.STREAM_CODEC, TridentHolderContents::trident,
            DataComponentPatch.STREAM_CODEC, TridentHolderContents::holderComponents,
            TridentHolderContents::new
    );

    public static TridentHolderContents ofPresent(ItemStack tridentStack) {
        return ofPresent(tridentStack, DataComponentPatch.EMPTY);
    }

    public static TridentHolderContents ofPresent(ItemStack tridentStack, DataComponentPatch holderComponents) {
        return new TridentHolderContents(true, ItemStackTemplate.fromNonEmptyStack(tridentStack.copyWithCount(1)), holderComponents);
    }

    public boolean hasPresentTrident() {
        return this.present && this.trident != null;
    }

    public ItemStack createTridentStack() {
        return this.trident.create();
    }

    public TridentHolderContents withPresent(boolean present) {
        return new TridentHolderContents(present, this.trident, this.holderComponents);
    }
}
