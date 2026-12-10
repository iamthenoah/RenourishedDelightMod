package com.than00ber.renourisheddelight.neoforge.event;

import com.than00ber.renourisheddelight.client.overlay.HealthBarCompat;
import com.than00ber.renourisheddelight.food.DietHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(Dist.CLIENT)
public final class RenderEvent {

    private static final int ROW_HEIGHT = 10;
    private static final Identifier FARMERS_DELIGHT_NOURISHMENT = Identifier.fromNamespaceAndPath("farmersdelight", "nourishment");

    private static int leftHeight;

    @SubscribeEvent
    public static void onRenderGuiLayerEventPre(RenderGuiLayerEvent.Pre event) {
        if (event.getName().equals(VanillaGuiLayers.PLAYER_HEALTH)) {
            leftHeight = Minecraft.getInstance().gui.hud.leftHeight;
        }
        if (event.getName().equals(VanillaGuiLayers.FOOD_LEVEL)) {
            if (!(Minecraft.getInstance().player instanceof DietHolder holder) || holder.getDiet().getSlots().isEmpty()) {
                event.setCanceled(true);
            }
        }
        if (event.getName().equals(FARMERS_DELIGHT_NOURISHMENT)) {
            event.setCanceled(true); // our food bar replaces the hunger bar that this layer draws over
        }
    }

    @SubscribeEvent
    public static void onRenderGuiLayerEventPost(RenderGuiLayerEvent.Post event) {
        if (event.getName().equals(VanillaGuiLayers.PLAYER_HEALTH) && HealthBarCompat.compactHealthBar()) {
            Hud hud = Minecraft.getInstance().gui.hud;

            if (hud.leftHeight != leftHeight) {
                hud.leftHeight = leftHeight + ROW_HEIGHT;
            }
        }
    }
}
