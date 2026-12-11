package com.than00ber.renourisheddelight.mixin.client;

import com.than00ber.renourisheddelight.client.atlas.TextureAtlasResourceLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ReloadableResourceManager.class)
public abstract class ReloadableResourceManagerMixin {

    @Inject(method = "createReload", at = @At("RETURN"))
    private void renourisheddelight$createReload(CallbackInfoReturnable<ReloadInstance> callback) {
        callback.getReturnValue().done().thenRunAsync(TextureAtlasResourceLoader.getInstance()::build, Minecraft.getInstance());
    }
}
