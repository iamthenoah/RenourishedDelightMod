package com.than00ber.renourisheddelight.compat.client;

import com.mojang.blaze3d.platform.Window;
import com.than00ber.renourisheddelight.client.overlay.FoodBarOverlay;
import com.than00ber.renourisheddelight.config.ClientConfiguration;
import com.than00ber.renourisheddelight.config.CommonConfiguration;
import com.than00ber.renourisheddelight.food.ConsumableFoodInstance;
import com.than00ber.renourisheddelight.food.DietHolder;
import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public final class HudPositionScreen extends Screen {

    private static final Item[] PREVIEW_POOL = {
            Items.BREAD, Items.APPLE, Items.COOKED_BEEF, Items.GOLDEN_CARROT, Items.COOKIE, Items.CARROT
    };

    private final @Nullable Screen parent;
    private final List<ConsumableFoodInstance> previewSlots;
    private final int boxWidth;
    private final int boxHeight = 9;
    private int offsetX;
    private int offsetY;
    private boolean dragging;
    private double dragStartMouseX;
    private double dragStartMouseY;
    private int dragStartOffsetX;
    private int dragStartOffsetY;

    public HudPositionScreen(@Nullable Screen parent) {
        super(Component.translatable("config.renourisheddelight.client.hud_position"));
        this.parent = parent;
        ClientConfiguration config = ClientConfiguration.getInstance();
        this.offsetX = config.foodBarOffsetX;
        this.offsetY = config.foodBarOffsetY;
        this.previewSlots = buildPreviewSlots();
        this.boxWidth = Math.max(9, FoodBarOverlay.countIconSlots(previewSlots) * 8 + 1);
    }

    private static List<ConsumableFoodInstance> buildPreviewSlots() {
        Player player = Minecraft.getInstance().player;

        if (player instanceof DietHolder holder) {
            List<ConsumableFoodInstance> real = holder.getDiet().getSlots();
            if (!real.isEmpty()) return real;
        }
        return buildRandomPreviewSlots();
    }

    private static List<ConsumableFoodInstance> buildRandomPreviewSlots() {
        Random random = new Random();
        List<Item> pool = new ArrayList<>(List.of(PREVIEW_POOL));
        Collections.shuffle(pool, random);
        int count = 2 + random.nextInt(3);
        List<ConsumableFoodInstance> slots = new ArrayList<>();

        for (int i = 0; i < Math.min(count, pool.size()); i++) {
            Item item = pool.get(i);
            ConsumableFoodInstance instance = ConsumableFoodInstance.create(item, CommonConfiguration.getInstance().getFoodConfig());
            instance.tick(random.nextInt(Math.max(1, instance.duration())));
            slots.add(instance);
        }
        return slots;
    }

    @Override
    protected void init() {
        clampOffsets();
    }

    private static int anchorX() {
        return FoodBarOverlay.anchorX(Minecraft.getInstance().getWindow().getGuiScaledWidth());
    }

    private static int anchorY() {
        return FoodBarOverlay.anchorY(Minecraft.getInstance().getWindow().getGuiScaledHeight());
    }

    private int hudX() {
        return anchorX() + offsetX;
    }

    private int hudY() {
        return anchorY() + offsetY;
    }

    private void clampOffsets() {
        Window window = Minecraft.getInstance().getWindow();
        int screenWidth = window.getGuiScaledWidth();
        int screenHeight = window.getGuiScaledHeight();

        int minX = 1 - anchorX();
        int maxX = screenWidth - boxWidth - 1 - anchorX();
        int minY = 1 - anchorY();
        int maxY = screenHeight - boxHeight - 1 - anchorY();

        offsetX = Math.clamp(offsetX, minX, maxX);
        offsetY = Math.clamp(offsetY, minY, maxY);
    }

    private boolean isHoveringHud(double mouseX, double mouseY) {
        int x = hudX();
        int y = hudY();
        return mouseX >= x - 1 && mouseX <= x + boxWidth + 1 && mouseY >= y - 1 && mouseY <= y + boxHeight + 1;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (Minecraft.getInstance().level == null) {
            graphics.fill(0, 0, width, height, 0xFF101010);
        }

        int x = hudX();
        int y = hudY();
        FoodBarOverlay.renderPreview(graphics, x, y, previewSlots);

        int centerY = height / 2;
        graphics.centeredText(font, title, width / 2, centerY - 10, 0xFFFFFFFF);
        graphics.centeredText(font, Component.translatable("config.renourisheddelight.client.hud_position.hint").withStyle(ChatFormatting.GRAY), width / 2, centerY + 10, 0xFFAAAAAA);

        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();

        if (button == 0 && isHoveringHud(mouseX, mouseY)) {
            dragging = true;
            dragStartMouseX = mouseX;
            dragStartMouseY = mouseY;
            dragStartOffsetX = offsetX;
            dragStartOffsetY = offsetY;
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        double mouseX = event.x();
        double mouseY = event.y();

        if (dragging) {
            offsetX = dragStartOffsetX + (int) Math.round(mouseX - dragStartMouseX);
            offsetY = dragStartOffsetY + (int) Math.round(mouseY - dragStartMouseY);
            clampOffsets();
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }

    @Override
    public void onClose() {
        ClientConfiguration config = ClientConfiguration.getInstance();
        config.foodBarOffsetX = offsetX;
        config.foodBarOffsetY = offsetY;
        AutoConfig.getConfigHolder(ClientConfiguration.class).save();
        minecraft.gui.setScreen(parent);
    }
}
