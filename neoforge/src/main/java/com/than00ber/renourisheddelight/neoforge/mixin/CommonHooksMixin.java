package com.than00ber.renourisheddelight.neoforge.mixin;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.CommonHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CommonHooks.class, remap = false)
public abstract class CommonHooksMixin {

    // the diet is synced data on Player, which NeoForge only warns about in production but rejects in dev
    @Inject(method = "verifyEntityDataAccessorRegistration", at = @At("HEAD"), cancellable = true)
    private static void renourisheddelight$allowPlayerData(Class<?> declaring, Class<? extends SyncedDataHolder> entity, CallbackInfo callback) {
        if (entity == Player.class) callback.cancel();
    }
}
