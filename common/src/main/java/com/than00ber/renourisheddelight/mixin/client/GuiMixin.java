package com.than00ber.renourisheddelight.mixin.client;

import com.than00ber.renourisheddelight.client.overlay.CompactHealthBar;
import com.than00ber.renourisheddelight.client.overlay.FoodBarOverlay;
import com.than00ber.renourisheddelight.client.overlay.HealthBarCompat;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class GuiMixin {

    @Unique private static final int HEART_SIZE = 9;

    @Shadow @Final private RandomSource healthExtractionRandom;
    @Shadow private int tickCount;

    @Unique private boolean renourisheddelight$clipActive;
    @Unique private boolean renourisheddelight$clipBlinking;
    @Unique private int renourisheddelight$clipX;
    @Unique private int renourisheddelight$clipY;
    @Unique private int renourisheddelight$clipDrawY;

    @Inject(method = "extractHearts", at = @At("HEAD"), cancellable = true)
    private void renourisheddelight$renderHeartsStart(GuiGraphicsExtractor guiGraphics, Player player, int left, int top, int rowHeight, int regenIndex, float maxHealth, int health, int displayHealth, int absorptionAmount, boolean highlight, CallbackInfo callback) {
        renourisheddelight$clipActive = false;
        renourisheddelight$clipBlinking = highlight;

        if (HealthBarCompat.compactHealthBar()) {
            CompactHealthBar.render(guiGraphics, player, healthExtractionRandom, left, top, tickCount, regenIndex >= 0, maxHealth, health, displayHealth, absorptionAmount, highlight);
            callback.cancel();
            return;
        }
        if (HealthBarCompat.clipOddMaxHealthHeart() && Mth.ceil(maxHealth) % 2 != 0) {
            int index = Mth.ceil((double) maxHealth / 2.0) - 1;
            int row = index / 10;
            int col = index % 10;

            renourisheddelight$clipX = left + col * 8;
            renourisheddelight$clipY = top - row * rowHeight;
            renourisheddelight$clipDrawY = renourisheddelight$clipY;
            renourisheddelight$clipActive = true;
        }
    }

    @Inject(method = "extractHearts", at = @At("RETURN"))
    private void renourisheddelight$renderHeartsEnd(GuiGraphicsExtractor guiGraphics, Player player, int left, int top, int rowHeight, int regenIndex, float maxHealth, int health, int displayHealth, int absorptionAmount, boolean highlight, CallbackInfo callback) {
        if (renourisheddelight$clipActive) {
            int edge = renourisheddelight$clipX + HEART_SIZE / 2;
            int color = renourisheddelight$clipBlinking ? 0xFFFFFFFF : 0xFF000000;
            guiGraphics.fill(edge + 1, renourisheddelight$clipDrawY + 2, edge + 2, renourisheddelight$clipDrawY + HEART_SIZE - 1, color);
        }
    }

    @Inject(method = "extractHeart", at = @At("HEAD"))
    private void renourisheddelight$renderHeartStart(GuiGraphicsExtractor guiGraphics, @Coerce Object heartType, int x, int y, boolean hardcore, boolean blinking, boolean half, CallbackInfo callback) {
        if (renourisheddelight$matchesClipTarget(x, y)) {
            renourisheddelight$clipDrawY = y;
            guiGraphics.enableScissor(x, y, x + (HEART_SIZE + 1) / 2, y + HEART_SIZE);
        }
    }

    @Inject(method = "extractHeart", at = @At("RETURN"))
    private void renourisheddelight$renderHeartEnd(GuiGraphicsExtractor guiGraphics, @Coerce Object heartType, int x, int y, boolean hardcore, boolean blinking, boolean half, CallbackInfo callback) {
        if (renourisheddelight$matchesClipTarget(x, y)) {
            guiGraphics.disableScissor();
        }
    }

    @Inject(method = "extractFood", at = @At("HEAD"), cancellable = true)
    private void renourisheddelight$renderFood(GuiGraphicsExtractor guiGraphics, Player player, int y, int x, CallbackInfo callback) {
        FoodBarOverlay.render(guiGraphics, x, y);
        callback.cancel();
    }

    @Unique
    private boolean renourisheddelight$matchesClipTarget(int x, int y) {
        return renourisheddelight$clipActive && x == renourisheddelight$clipX && y >= renourisheddelight$clipY - 2 && y <= renourisheddelight$clipY + 1;
    }
}
