package com.than00ber.renourisheddelight.client.atlas;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;

public record Texture(Identifier name, int u, int v, int dimensions, int atlasWidth, int atlasHeight) {

    public void render(GuiGraphicsExtractor graphics, int x, int y, int color) {
        render(graphics, x, y, dimensions, color);
    }

    public void render(GuiGraphicsExtractor graphics, int x, int y, int width, int color) {
        if (width <= 0) return;
        // GuiGraphicsExtractor batches draws since 1.21.2, so the tint goes in as vertex color rather than shader color
        graphics.blit(GuiPipeline.TEXTURED, name, x, y, u, v, Math.min(width, dimensions), dimensions, atlasWidth, atlasHeight, color);
    }
}