package com.quietus.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.quietus.entity.ChannelingLightningBolt;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Restricts Channeling lightning bolts to a 24-block sound radius, no fire blocks, no sky flash, and no item destruction. */
@Mixin(LightningBolt.class)
public abstract class LightningBoltMixin {
    // Vanilla sound attenuation distance is 16 blocks per unit volume (1.5 * 16 = 24 blocks).
    @Unique
    private static final float QUIETUS$CHANNELING_SOUND_VOLUME = 1.5F;

    @WrapOperation(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;playLocalSound(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V"
            )
    )
    private void quietus$limitChannelingSoundRadius(
            Level level,
            double x,
            double y,
            double z,
            SoundEvent sound,
            SoundSource source,
            float volume,
            float pitch,
            boolean distanceDelay,
            Operation<Void> original
    ) {
        if ((Object) this instanceof ChannelingLightningBolt) {
            volume = Math.min(volume, QUIETUS$CHANNELING_SOUND_VOLUME);
        }
        original.call(level, x, y, z, sound, source, volume, pitch, distanceDelay);
    }

    @Inject(method = "spawnFire", at = @At("HEAD"), cancellable = true)
    private void quietus$preventChannelingFire(int additionalSources, CallbackInfo ci) {
        if ((Object) this instanceof ChannelingLightningBolt) {
            ci.cancel();
        }
    }

    @WrapOperation(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;setSkyFlashTime(I)V"
            )
    )
    private void quietus$preventChannelingSkyFlash(Level level, int skyFlashTime, Operation<Void> original) {
        if ((Object) this instanceof ChannelingLightningBolt) {
            return;
        }
        original.call(level, skyFlashTime);
    }

    @WrapOperation(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;thunderHit(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LightningBolt;)V"
            )
    )
    private void quietus$protectItemsFromChannelingLightning(
            Entity entity,
            ServerLevel level,
            LightningBolt lightningBolt,
            Operation<Void> original
    ) {
        if ((Object) this instanceof ChannelingLightningBolt && entity instanceof ItemEntity) {
            return;
        }
        original.call(entity, level, lightningBolt);
    }
}
