package com.quietus.client.model.item;

import com.mojang.serialization.MapCodec;
import com.quietus.item.TridentHolderItem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import org.joml.Matrix4fc;
import org.jspecify.annotations.Nullable;

/**
 * Renders the trident currently stored inside a {@code quietus:trident_holder}
 * underneath the active holder overlay, mirroring vanilla's bundle selected-item model.
 */
public class TridentHolderStoredItemModel implements ItemModel {
    private static final ItemModel INSTANCE = new TridentHolderStoredItemModel();
    private static final ThreadLocal<UsingContext> DELEGATED_USE = new ThreadLocal<>();

    private record UsingContext(LivingEntity owner, ItemStack stack) {}

    /** True while rendering a trident delegated from a holder that {@code owner} is actively using. */
    public static boolean isDelegatingUse(LivingEntity owner, ItemStack stack) {
        UsingContext ctx = DELEGATED_USE.get();
        return ctx != null && ctx.owner == owner && ctx.stack == stack;
    }

    @Override
    public void update(
            ItemStackRenderState output,
            ItemStack item,
            ItemModelResolver resolver,
            ItemDisplayContext displayContext,
            @Nullable ClientLevel level,
            @Nullable ItemOwner owner,
            int seed
    ) {
        output.appendModelIdentityElement(this);
        ItemStackTemplate stored = TridentHolderItem.getPresentTrident(item);
        if (stored != null) {
            ItemStack storedStack = stored.create();
            LivingEntity living = owner != null ? owner.asLivingEntity() : null;
            boolean delegatingUse = living != null && living.isUsingItem() && living.getUseItem() == item;
            if (delegatingUse) {
                UsingContext previous = DELEGATED_USE.get();
                DELEGATED_USE.set(new UsingContext(living, storedStack));
                try {
                    resolver.appendItemLayers(output, storedStack, displayContext, level, owner, seed);
                } finally {
                    if (previous != null) {
                        DELEGATED_USE.set(previous);
                    } else {
                        DELEGATED_USE.remove();
                    }
                }
            } else {
                resolver.appendItemLayers(output, storedStack, displayContext, level, owner, seed);
            }
        }
    }

    public record Unbaked() implements ItemModel.Unbaked {
        public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
            return TridentHolderStoredItemModel.INSTANCE;
        }

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
        }
    }
}
