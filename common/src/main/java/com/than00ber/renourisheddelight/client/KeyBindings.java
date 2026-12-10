package com.than00ber.renourisheddelight.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import com.than00ber.renourisheddelight.RenourishedDelightMod;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class KeyBindings {

    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(RenourishedDelightMod.key("main"));
    public static final KeyMapping VIEW_NUTRITION = new KeyMapping("key.renourisheddelight.view_nutrition", InputConstants.KEY_LSHIFT, CATEGORY);

    public static boolean isDown(KeyMapping mapping) {
        if (!mapping.isUnbound()) {
            InputConstants.Key key = InputConstants.getKey(mapping.saveString());
            Window window = Minecraft.getInstance().getWindow();

            return switch (key.getType()) {
                case KEYSYM -> InputConstants.isKeyDown(window, key.getValue());
                case MOUSE -> GLFW.glfwGetMouseButton(window.handle(), key.getValue()) == GLFW.GLFW_PRESS;
                case SCANCODE -> false;
            };
        }
        return false;
    }
}
