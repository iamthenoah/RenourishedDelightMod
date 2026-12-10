package com.than00ber.renourisheddelight.mixin.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Minecraft.class)
public interface MinecraftAccessor {

    // since 1.21.2 item render types bind the main render target themselves, so offscreen
    // item renders only land in our own target while it stands in as the main one
    @Mutable
    @Accessor("mainRenderTarget")
    void renourisheddelight$setMainRenderTarget(RenderTarget target);
}
