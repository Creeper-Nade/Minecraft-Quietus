package com.quietus.client.model.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.quietus.Quietus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.object.projectile.TridentModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Shared renderer for the Channeling trident electric flash effect.
 * Used both while charging a trident in hand ({@link ChannelingTridentItemModel}) and while a
 * thrown Channeling trident is in flight before landing.
 */

public final class ChannelingFlashEffect {
    public static final ContextKey<Data> RENDER_STATE_KEY =
            new ContextKey<>(Identifier.fromNamespaceAndPath(Quietus.MODID, "channeling_flash"));

    private static final Identifier SPARKLE_TEXTURE =
            Identifier.fromNamespaceAndPath(Quietus.MODID, "textures/item/channeling_sparkle.png");
    private static final RenderType SPARKLE_RENDER_TYPE =
            RenderTypes.entityTranslucentEmissive(SPARKLE_TEXTURE, false);

    private static final int FRAME_COUNT = 4;
    private static final int VARIANT_COUNT = 3;
    private static final int EMITTER_COUNT = 4;
    private static final float CAMERA_DEPTH_BIAS = 0.035F;

    /**
     * Spawn bounds around the trident tip/head in {@link TridentModel} local space
     * (1 model unit = 1/16 block). Vanilla trident head geometry:
     * - middle_spike tip: (0, -4, 0)
     * - left_spike tip:   (-2, -3, 0)
     * - right_spike tip:  (2, -3, 0)
     * - base crossbar:    y in [0, 2], x in [-1.5, 1.5]
     */
    private static final float TIP_MIN_Y = -5.0F / 16.0F;
    private static final float TIP_MAX_Y = 1.5F / 16.0F;
    /**
     * With 8x8 sprites at 1:1 pixel parity (half-extent = 4/16 = 0.25F), Frame 2's tip (row 1)
     * sits 3px ahead of center and its tail (row 6) sits 2px behind center. Placing center in
     * [4.0, 6.5] px keeps the tip right around the prongs (1.0–3.5 px from the central axis).
     */
    private static final float TIP_MIN_RADIUS = 4.0F / 16.0F;
    private static final float TIP_MAX_RADIUS = 6.5F / 16.0F;

    /** Exact 1:1 pixel parity with {@link TridentModel}: 8 sprite texels = 8 model units = 0.5 block. */
    private static final float PIXEL_PARITY_HALF_SIZE = 4.0F / 16.0F;

    /** Slight per-slot window-rate variation so emissions never fall into a synchronized beat. */
    private static final float[] EMITTER_RATES = {
            0.062F, 0.074F, 0.083F, 0.069F
    };

    private ChannelingFlashEffect() {
    }

    public static void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, Data data) {
        float speedMult = data.weatherActive() ? 1.35F : 1.0F;
        float baseAlpha = data.weatherActive() ? 1.0F : 0.88F;
        int tintRed = data.weatherActive() ? 245 : 215;
        int tintGreen = 252;
        int tintBlue = 255;

        Quaternionf camRot = new Quaternionf(Minecraft.getInstance().gameRenderer.getMainCamera().rotation());
        Vector3f camRight = new Vector3f(1.0F, 0.0F, 0.0F).rotate(camRot);
        Vector3f camUp = new Vector3f(0.0F, 1.0F, 0.0F).rotate(camRot);
        Vector3f camForward = new Vector3f(0.0F, 0.0F, 1.0F).rotate(camRot);

        submitNodeCollector.submitCustomGeometry(poseStack, SPARKLE_RENDER_TYPE, (pose, buffer) -> {
            Matrix4f matrix = pose.pose();
            Vector3f center = new Vector3f();
            Vector3f axisPoint = new Vector3f();
            Vector3f toAxis = new Vector3f();

            float spawnChance = Mth.lerp(data.chargeProgress(), 0.45F, data.weatherActive() ? 0.92F : 0.80F);

            for (int slot = 0; slot < EMITTER_COUNT; slot++) {
                float slotOffset = slot * 0.37F;
                float raw = data.animTime() * EMITTER_RATES[slot] * speedMult + slotOffset;
                int windowIndex = Mth.floor(raw);
                float windowT = raw - windowIndex;

                // Random chance to stay silent during this window for organic bursty timing.
                if (randFloat(slot, windowIndex, 0) > spawnChance) {
                    continue;
                }

                // Random start time and duration within this window.
                float duration = Mth.lerp(randFloat(slot, windowIndex, 1), 0.32F, 0.76F);
                float start = randFloat(slot, windowIndex, 2) * (1.0F - duration);
                float cycle = (windowT - start) / duration;
                if (cycle <= 0.0F || cycle >= 1.0F) {
                    continue;
                }

                // Pulse smoothly in and out across the 4 sprite frames.
                float pulse = Mth.sin(cycle * Mth.PI);
                float alphaFloat = baseAlpha * pulse;
                if (alphaFloat < 0.12F) {
                    continue;
                }

                int variant = Math.floorMod(mixHash(slot, windowIndex, 6), VARIANT_COUNT);
                float u0 = variant / (float) VARIANT_COUNT;
                float u1 = (variant + 1) / (float) VARIANT_COUNT;

                int frame = Math.min(FRAME_COUNT - 1, (int) (cycle * FRAME_COUNT));
                float v0 = frame / (float) FRAME_COUNT;
                float v1 = (frame + 1) / (float) FRAME_COUNT;

                // Random stationary position around the trident tip for this emission.
                float localY = Mth.lerp(randFloat(slot, windowIndex, 3), TIP_MIN_Y, TIP_MAX_Y);
                float radius = Mth.lerp(randFloat(slot, windowIndex, 4), TIP_MIN_RADIUS, TIP_MAX_RADIUS);
                float angle = randFloat(slot, windowIndex, 5) * Mth.TWO_PI;
                float localX = Mth.cos(angle) * radius;
                float localZ = Mth.sin(angle) * radius;

                matrix.transformPosition(localX, localY, localZ, center);
                matrix.transformPosition(0.0F, localY, 0.0F, axisPoint);
                toAxis.set(axisPoint).sub(center);

                // Project the inward-to-axis vector onto the camera billboard plane so the
                // flash tip (v = 0) always points toward the trident's central axis on screen.
                float projRight = toAxis.dot(camRight);
                float projUp = toAxis.dot(camUp);
                float projLenSq = projRight * projRight + projUp * projUp;
                if (projLenSq < 1.0E-5F) {
                    continue;
                }
                float invLen = Mth.invSqrt(projLenSq);
                float dirR = projRight * invLen;
                float dirU = projUp * invLen;

                center.fma(CAMERA_DEPTH_BIAS, camForward);

                // Fixed size matching TridentModel pixel density (no pulsing or random scaling).
                float halfWidth = PIXEL_PARITY_HALF_SIZE;
                float halfLength = PIXEL_PARITY_HALF_SIZE;

                // flashUp points toward the central axis (v = 0, bright tip).
                float ux = (camRight.x * dirR + camUp.x * dirU) * halfLength;
                float uy = (camRight.y * dirR + camUp.y * dirU) * halfLength;
                float uz = (camRight.z * dirR + camUp.z * dirU) * halfLength;

                // flashRight = flashUp x camForward, keeping counter-clockwise winding toward the camera.
                float rx = (camRight.x * dirU - camUp.x * dirR) * halfWidth;
                float ry = (camRight.y * dirU - camUp.y * dirR) * halfWidth;
                float rz = (camRight.z * dirU - camUp.z * dirR) * halfWidth;

                int color = ARGB.color(Mth.clamp((int) (alphaFloat * 255.0F), 0, 255), tintRed, tintGreen, tintBlue);

                // Counter-clockwise quad facing the camera, tip (v = 0) pointing toward central axis.
                addVertex(buffer, center.x - rx + ux, center.y - ry + uy, center.z - rz + uz, color, u0, v0, camForward);
                addVertex(buffer, center.x - rx - ux, center.y - ry - uy, center.z - rz - uz, color, u0, v1, camForward);
                addVertex(buffer, center.x + rx - ux, center.y + ry - uy, center.z + rz - uz, color, u1, v1, camForward);
                addVertex(buffer, center.x + rx + ux, center.y + ry + uy, center.z + rz + uz, color, u1, v0, camForward);
            }
        });
    }

    private static int mixHash(int slot, int windowIndex, int salt) {
        int hash = slot * 0x9E3779B9 ^ windowIndex * 0x85EBCA6B ^ salt * 0xC2B2AE35;
        hash ^= (hash >>> 16);
        hash *= 0x7FEB352D;
        hash ^= (hash >>> 15);
        hash *= 0x846CA68B;
        hash ^= (hash >>> 16);
        return hash;
    }

    private static float randFloat(int slot, int windowIndex, int salt) {
        return (mixHash(slot, windowIndex, salt) >>> 8) * (1.0F / (1 << 24));
    }

    private static void addVertex(
            VertexConsumer buffer,
            float x,
            float y,
            float z,
            int color,
            float u,
            float v,
            Vector3f normal
    ) {
        buffer.addVertex(
                x, y, z,
                color,
                u, v,
                OverlayTexture.NO_OVERLAY,
                LightCoordsUtil.FULL_BRIGHT,
                normal.x, normal.y, normal.z
        );
    }

    public record Data(float animTime, float chargeProgress, boolean weatherActive) {
    }
}
