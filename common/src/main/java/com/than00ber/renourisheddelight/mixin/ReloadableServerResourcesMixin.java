package com.than00ber.renourisheddelight.mixin;

import com.than00ber.renourisheddelight.food.DietRestrictions;
import net.minecraft.server.ReloadableServerResources;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ReloadableServerResources.class)
public abstract class ReloadableServerResourcesMixin {

    @Inject(method = "updateStaticRegistryTags", at = @At("TAIL"))
    private void renourisheddelight$updateStaticRegistryTags(CallbackInfo callback) {
        DietRestrictions.server().onUpdateTags();
    }
}
