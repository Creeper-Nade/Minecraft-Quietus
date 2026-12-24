package com.quietus.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.quietus.client.model.item.ChannelingFlashEffect;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ThrownTridentRenderer;
import net.minecraft.client.renderer.entity.state.ThrownTridentRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Renders {@link ChannelingFlashEffect} around in-flight thrown Channeling tridents before they land. */
@Mixin(ThrownTridentRenderer.class)
public abstract class ThrownTridentRendererMixin {
    @Inject(
            method = "submit",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V"
            )
    )
    private void quietus$submitChannelingFlash(
            ThrownTridentRenderState state,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            CameraRenderState camera,
            CallbackInfo ci
    ) {
        ChannelingFlashEffect.Data flashData = state.getRenderData(ChannelingFlashEffect.RENDER_STATE_KEY);
        if (flashData != null) {
            ChannelingFlashEffect.submit(poseStack, submitNodeCollector, flashData);
        }
    }
}
