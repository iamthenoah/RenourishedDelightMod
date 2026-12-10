package com.than00ber.renourisheddelight.client.atlas;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.GpuFence;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.than00ber.renourisheddelight.RenourishedDelightMod;
import com.than00ber.renourisheddelight.config.ClientConfiguration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Projection;
import net.minecraft.client.renderer.ProjectionMatrixBuffer;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.InactiveProfiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector4f;

import java.util.*;

public class TextureAtlasResourceLoader extends SimplePreparableReloadListener<Set<Item>> {

    public static final Identifier ID = RenourishedDelightMod.key("item_atlas");
    private static final TextureAtlasResourceLoader INSTANCE = new TextureAtlasResourceLoader();
    private static final int MINI_SIZE = 9;
    private static final int LARGE_SIZE = 18;

    private @Nullable ProjectionMatrixBuffer projection;

    public static TextureAtlasResourceLoader getInstance() {
        return INSTANCE;
    }

    private @Nullable TextureAtlas miniAtlas;
    private @Nullable TextureAtlas largeAtlas;

    public @Nullable TextureAtlas getMiniAtlas() {
        return miniAtlas;
    }

    public @Nullable TextureAtlas getLargeAtlas() {
        return largeAtlas;
    }

    // runs off-thread: only collects which items need an icon (AI)
    @Override
    protected @NotNull Set<Item> prepare(@NotNull ResourceManager manager, @NotNull ProfilerFiller profiler) {
        return collectItems();
    }

    // item components are only bound once a world is joined, so the atlas is (re)built from there
    public void generate() {
        apply(collectItems(), Minecraft.getInstance().getResourceManager(), InactiveProfiler.INSTANCE);
    }

    private static Set<Item> collectItems() {
        Set<Item> items = new LinkedHashSet<>();
        if (!Items.APPLE.builtInRegistryHolder().areComponentsBound()) return items;
        BuiltInRegistries.ITEM.stream().filter(x -> x.components().has(DataComponents.FOOD)).forEach(items::add);
        BuiltInRegistries.BLOCK.forEach(x -> items.add(x.asItem()));
        items.remove(Items.AIR);
        return items;
    }

    // runs on the render thread, as rendering items needs the GL context
    @Override
    protected void apply(@NotNull Set<Item> items, @NotNull ResourceManager manager, @NotNull ProfilerFiller profiler) {
        if (items.isEmpty()) return;
        long startNanos = System.nanoTime();

        try {
            TextureAtlas.Builder miniBuilder = new TextureAtlas.Builder("mini", MINI_SIZE, items.size());
            TextureAtlas.Builder largeBuilder = new TextureAtlas.Builder("large", LARGE_SIZE, items.size());
            int[] palette = getColorPalette(getGoldenPaletteItem());

            for (Item item : items) {
                appendItem(miniBuilder, item, MINI_SIZE, palette);
                appendItem(largeBuilder, item, LARGE_SIZE, palette);
            }
            TextureAtlas mini = miniBuilder.done();
            TextureAtlas large = largeBuilder.done();

            if (mini.textures().isEmpty() || large.textures().isEmpty()) {
                mini.release();
                large.release();
                throw new IllegalStateException("no item textures could be rendered");
            }
            if (miniAtlas != null) miniAtlas.release();
            if (largeAtlas != null) largeAtlas.release();
            miniAtlas = mini;
            largeAtlas = large;
            RenourishedDelightMod.LOGGER.info("Item icon atlas generated in {} ms", (System.nanoTime() - startNanos) / 1_000_000L);
        } catch (Exception exception) {
            RenourishedDelightMod.LOGGER.error("Failed to generate item icon atlas", exception);
        }
    }

    private void appendItem(TextureAtlas.Builder builder, Item item, int dimensions, int @Nullable [] palette) {
        try (NativeImage base = itemToNativeImage(item, dimensions)) {
            if (base != null) {
                try (NativeImage hunger = makeHunger(base);
                        NativeImage silhouette = makeSilhouette(base);
                        NativeImage outlined = makeOutlined(base);
                        NativeImage golden = makeGolden(base, palette)) {
                    builder.appendTexture(0, item, base)
                            .appendTexture(1, item, hunger)
                            .appendTexture(2, item, silhouette)
                            .appendTexture(3, item, outlined)
                            .appendTexture(4, item, golden);
                }
            }
        }
    }

    private @Nullable NativeImage itemToNativeImage(Item item, int dimensions) {
        Minecraft minecraft = Minecraft.getInstance();
        ItemStack stack = new ItemStack(item);

        RenderTarget target = new TextureTarget("Renourished Delight icon", dimensions, dimensions, GpuFormat.RGBA8_UNORM, GpuFormat.D32_FLOAT);
        RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(target.getColorTexture(), new Vector4f(0F), target.getDepthTexture(), 0.0); // depth is reversed (near = 1)

        RenderSystem.backupProjectionMatrix();
        if (projection == null) projection = new ProjectionMatrixBuffer("renourisheddelight_atlas");
        Projection ortho = new Projection();
        ortho.setupOrtho(-1000, 1000, 16, 16, true);
        RenderSystem.setProjectionMatrix(projection.getBuffer(ortho), ProjectionType.ORTHOGRAPHIC);

        PoseStack poseStack = new PoseStack();
        poseStack.pushPose();
        poseStack.translate(8F, 8F, 0F); // centred, at the same depth vanilla item atlas uses
        poseStack.scale(1F, -1F, 1F); // flip Y to match screen coords
        poseStack.scale(16F, 16F, 16F); // scale to fill the 16x16 space
        minecraft.gameRenderer.lighting().setupFor(Lighting.Entry.ITEMS_FLAT);

        try {
            ItemStackRenderState state = new ItemStackRenderState();
            minecraft.getItemModelResolver().updateForTopItem(state, stack, ItemDisplayContext.GUI, null, null, 0);
            SubmitNodeStorage storage = new SubmitNodeStorage();
            state.submit(poseStack, storage, 0xF000F0, OverlayTexture.NO_OVERLAY, 0);
            // item draws land in our own target through a render pass on it
            try (FeatureRenderDispatcher.PreparedFrame frame = minecraft.gameRenderer.featureRenderDispatcher().prepareFrame(storage);
                    RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Renourished Delight icon", RenderPassLayouts.COLOR_DEPTH, target.getColorTextureView(), Optional.empty(), target.getDepthTextureView(), OptionalDouble.empty())) {
                RenderSystem.bindDefaultUniforms(pass);
                FeatureRenderDispatcher.renderAllFeatures(pass, frame);
            }

            NativeImage image = new NativeImage(dimensions, dimensions, false);
            downloadTexture(target, image);
            return image;
        } catch (Exception exception) {
            RenourishedDelightMod.LOGGER.debug("Failed to render icon for {}", item, exception);
            return null;
        } finally {
            poseStack.popPose();
            minecraft.gameRenderer.lighting().setupFor(Lighting.Entry.ITEMS_3D);
            RenderSystem.restoreProjectionMatrix();
            target.destroyBuffers();
        }
    }

    // a synchronous read: copyTextureToBuffer only calls back on a later frame, so wait on a fence instead
    private static void downloadTexture(RenderTarget target, NativeImage image) {
        GpuTexture texture = Objects.requireNonNull(target.getColorTexture());
        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
        int width = image.getWidth();
        int height = image.getHeight();
        int pixelSize = texture.getFormat().blockSize();
        int usage = GpuBuffer.USAGE_MAP_READ | GpuBuffer.USAGE_COPY_DST;

        try (GpuBuffer buffer = RenderSystem.getDevice().createBuffer(() -> "Renourished Delight icon", usage, width * height * pixelSize)) {
            encoder.copyTextureToBuffer(texture, buffer, 0, 0);

            try (GpuFence fence = encoder.createFence()) {
                encoder.submit(); // a fence can only be waited on once its commands are submitted
                fence.awaitCompletion(Long.MAX_VALUE);
            }
            try (GpuBufferSlice.MappedView view = buffer.map(true, false)) {
                // GPU rows start at the bottom
                for (int y = 0; y < height; y++) {
                    for (int x = 0; x < width; x++) {
                        image.setPixelABGR(x, height - 1 - y, view.data().getInt((x + y * width) * pixelSize));
                    }
                }
            }
        }
    }

    private NativeImage makeHunger(NativeImage base) {
        int width = base.getWidth();
        int height = base.getHeight();
        NativeImage output = new NativeImage(width, height, true);

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int pixel = base.getPixel(x, y);
                int a = (pixel >> 24) & 0xFF;

                if (a != 0) {
                    int r = (int) (((pixel >> 16) & 0xFF) * (1 - 0.2F) + 50 * 0.2F); // getPixel is ARGB; red and blue tints match the old ABGR output
                    int g = (int) (((pixel >> 8) & 0xFF) * (1 - 0.2F) + 120 * 0.2F);
                    int b = (int) ((pixel & 0xFF) * (1 - 0.2F) + 60 * 0.2F);
                    output.setPixel(x, y, (a << 24) | (r << 16) | (g << 8) | b);
                } else {
                    output.setPixel(x, y, 0x00000000);
                }
            }
        }
        return output;
    }

    private NativeImage makeOutlined(NativeImage input) {
        int width = input.getWidth();
        int height = input.getHeight();
        NativeImage output = new NativeImage(width, height, true);

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int a = (input.getPixel(x, y) >> 24) & 0xFF;

                if (a == 0) {
                    boolean neighbor = x > 0 && ((input.getPixel(x - 1, y) >> 24) & 0xFF) != 0;
                    if (!neighbor && x < width - 1 && ((input.getPixel(x + 1, y) >> 24) & 0xFF) != 0) neighbor = true;
                    if (!neighbor && y > 0 && ((input.getPixel(x, y - 1) >> 24) & 0xFF) != 0) neighbor = true;
                    if (!neighbor && y < height - 1 && ((input.getPixel(x, y + 1) >> 24) & 0xFF) != 0) neighbor = true;
                    if (neighbor) output.setPixel(x, y, 0xFFFFFFFF);
                } else if (x == 0 || y == 0 || x == width - 1 || y == height - 1) {
                    output.setPixel(x, y, 0xFFFFFFFF);
                }
            }
        }
        return output;
    }

    private NativeImage makeSilhouette(NativeImage input) {
        int width = input.getWidth();
        int height = input.getHeight();
        NativeImage output = new NativeImage(width, height, true);

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int a = (input.getPixel(x, y) >> 24) & 0xFF;
                output.setPixel(x, y, a != 0 ? 0xFFFFFFFF : 0x00000000);
            }
        }
        return output;
    }

    private NativeImage makeGolden(NativeImage input, int @Nullable [] palette) {
        int width = input.getWidth();
        int height = input.getHeight();
        NativeImage output = new NativeImage(width, height, true);

        if (palette == null || palette.length == 0) {
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    output.setPixel(x, y, input.getPixel(x, y));
                }
            }
            return output;
        }
        float minBrightness = 1F;
        float maxBrightness = 0F;

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int pixel = input.getPixel(x, y);

                if (((pixel >> 24) & 0xFF) != 0) {
                    float brightness = brightness(pixel);
                    minBrightness = Math.min(minBrightness, brightness);
                    maxBrightness = Math.max(maxBrightness, brightness);
                }
            }
        }
        float range = Math.max(0.01F, maxBrightness - minBrightness);

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int pixel = input.getPixel(x, y);
                int a = (pixel >> 24) & 0xFF;

                if (a != 0) {
                    float t = (float) Math.pow((brightness(pixel) - minBrightness) / range, 0.7);
                    int index = Math.clamp((int) (t * (palette.length - 1)), 0, palette.length - 1);
                    output.setPixel(x, y, (a << 24) | (palette[index] & 0x00FFFFFF));
                } else {
                    output.setPixel(x, y, 0x00000000);
                }
            }
        }
        return output;
    }

    private int @Nullable [] getColorPalette(Item item) {
        try (NativeImage image = itemToNativeImage(item, 16)) {
            if (image != null) {
                List<Integer> pixels = new ArrayList<>();

                for (int x = 0; x < image.getWidth(); x++) {
                    for (int y = 0; y < image.getHeight(); y++) {
                        int pixel = image.getPixel(x, y);
                        if (((pixel >> 24) & 0xFF) != 0) pixels.add(pixel);
                    }
                }
                if (pixels.isEmpty()) return null;
                pixels.sort((p1, p2) -> Float.compare(brightness(p1), brightness(p2)));
                int[] palette = new int[pixels.size()];

                for (int i = 0; i < palette.length; i++) {
                    palette[i] = pixels.get(i);
                }
                return palette;
            }
        }
        return null;
    }

    private Item getGoldenPaletteItem() {
        try {
            Item item = BuiltInRegistries.ITEM.getValue(Identifier.parse(ClientConfiguration.getInstance().goldenPaletteItem));
            return item != Items.AIR ? item : Items.GOLDEN_CARROT;
        } catch (Exception exception) {
            return Items.GOLDEN_CARROT;
        }
    }

    private static float brightness(int pixel) {
        return Math.max((pixel >> 16) & 0xFF, Math.max((pixel >> 8) & 0xFF, pixel & 0xFF)) / 255F;
    }
}
