package com.than00ber.renourisheddelight.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.than00ber.renourisheddelight.network.SuppressHurtFlashPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

    @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
    private void renourisheddelight$bobHurt(CameraRenderState camera, PoseStack poseStack, CallbackInfo callback) {
        if (SuppressHurtFlashPayload.isSuppressed() && Minecraft.getInstance().getCameraEntity() instanceof LivingEntity entity) {
            entity.hurtTime = 0;
            entity.hurtDuration = 0;
            callback.cancel();
        }
    }
}
