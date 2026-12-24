package com.quietus.client.model.item;

import com.google.common.base.Suppliers;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Transformation;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.quietus.entity.ChannelingTridentAccess;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.projectile.TridentModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4fc;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/**
 * Custom item model for the trident while it is being charged (holding right-click).
 * Renders the vanilla {@link TridentModel} and, when enchanted with Channeling, overlays
 * {@link ChannelingFlashEffect}.
 */
public class ChannelingTridentItemModel implements ItemModel {
    private static final float CHARGE_FULL_TICKS = 10.0F;

    private final Renderer specialRenderer;
    private final ModelRenderProperties properties;
    private final Supplier<Vector3fc[]> extents;
    private final Matrix4fc transformation;

    public ChannelingTridentItemModel(Renderer specialRenderer, ModelRenderProperties properties, Matrix4fc transformation) {
        this.specialRenderer = specialRenderer;
        this.properties = properties;
        this.extents = Suppliers.memoize(() -> {
            Set<Vector3fc> results = new HashSet<>();
            specialRenderer.getExtents(results::add);
            return results.toArray(new Vector3fc[0]);
        });
        this.transformation = transformation;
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
        ItemStackRenderState.LayerRenderState layer = output.newLayer();
        if (item.hasFoil()) {
            ItemStackRenderState.FoilType foilType = ItemStackRenderState.FoilType.STANDARD;
            layer.setFoilType(foilType);
            output.setAnimated();
            output.appendModelIdentityElement(foilType);
        }

        ChannelingFlashEffect.Data data = null;
        if (ChannelingTridentAccess.hasChanneling(item)) {
            LivingEntity living = owner != null ? owner.asLivingEntity() : null;
            int useTicks = living != null && living.isUsingItem()
                    && (living.getUseItem() == item || TridentHolderStoredItemModel.isDelegatingUse(living, item))
                    ? living.getTicksUsingItem()
                    : 0;
            float chargeProgress = Mth.clamp(useTicks / CHARGE_FULL_TICKS, 0.0F, 1.0F);
            boolean weatherActive = level != null && (level.isRaining() || level.isThundering());
            float partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
            float animTime = level != null ? (float) (level.getGameTime() & 0xFFFFFL) + partialTick : 0.0F;
            data = new ChannelingFlashEffect.Data(animTime, chargeProgress, weatherActive);
            output.setAnimated();
        }

        layer.setExtents(this.extents);
        layer.setLocalTransform(this.transformation);
        layer.setupSpecialModel(this.specialRenderer, data);
        this.properties.applyToLayer(layer, displayContext);
    }

    public static class Renderer implements SpecialModelRenderer<ChannelingFlashEffect.Data> {
        private final TridentModel model;

        public Renderer(TridentModel model) {
            this.model = model;
        }

        @Override
        public ChannelingFlashEffect.@Nullable Data extractArgument(ItemStack stack) {
            return null;
        }

        @Override
        public void submit(
                ChannelingFlashEffect.@Nullable Data argument,
                PoseStack poseStack,
                SubmitNodeCollector submitNodeCollector,
                int lightCoords,
                int overlayCoords,
                boolean hasFoil,
                int outlineColor
        ) {
            submitNodeCollector.submitModelPart(
                    this.model.root(),
                    poseStack,
                    this.model.renderType(TridentModel.TEXTURE),
                    lightCoords,
                    overlayCoords,
                    null,
                    false,
                    hasFoil,
                    -1,
                    null,
                    outlineColor
            );

            if (argument != null) {
                ChannelingFlashEffect.submit(poseStack, submitNodeCollector, argument);
            }
        }

        @Override
        public void getExtents(Consumer<Vector3fc> output) {
            PoseStack poseStack = new PoseStack();
            this.model.root().getExtentsForGui(poseStack, output);
        }
    }

    public record Unbaked(Identifier base, Optional<Transformation> transformation) implements ItemModel.Unbaked {
        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
                instance -> instance.group(
                        Identifier.CODEC.fieldOf("base").forGetter(Unbaked::base),
                        Transformation.EXTENDED_CODEC.optionalFieldOf("transformation").forGetter(Unbaked::transformation)
                ).apply(instance, Unbaked::new)
        );

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            resolver.markDependency(this.base);
        }

        @Override
        public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
            Matrix4fc modelTransform = Transformation.compose(transformation, this.transformation);
            TridentModel tridentModel = new TridentModel(context.entityModelSet().bakeLayer(ModelLayers.TRIDENT));
            ModelBaker baker = context.blockModelBaker();
            ResolvedModel model = baker.getModel(this.base);
            TextureSlots textureSlots = model.getTopTextureSlots();
            ModelRenderProperties properties = ModelRenderProperties.fromResolvedModel(baker, model, textureSlots);
            return new ChannelingTridentItemModel(new Renderer(tridentModel), properties, modelTransform);
        }

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }
    }
}
