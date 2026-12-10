package com.than00ber.renourisheddelight.client.atlas;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.util.Objects;

public record Texture(Identifier name, DynamicTexture texture, int u, int v, int dimensions) {

    public void render(GuiGraphicsExtractor graphics, int x, int y, int color) {
        render(graphics, x, y, dimensions, color);
    }

    public void render(GuiGraphicsExtractor graphics, int x, int y, int width, int color) {
        if (width <= 0) return;
        NativeImage image = Objects.requireNonNull(texture.getPixels());
        // GuiGraphicsExtractor batches draws since 1.21.2, so the tint goes in as vertex color rather than shader color
        graphics.blit(RenderPipelines.GUI_TEXTURED, name, x, y, u, v, Math.min(width, dimensions), dimensions, image.getWidth(), image.getHeight(), color);
    }
}