package com.than00ber.renourisheddelight.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.than00ber.renourisheddelight.RenourishedDelightMod;
import net.minecraft.client.KeyMapping;
import org.lwjgl.sdl.SDLMouse;

public final class KeyBindings {

    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(RenourishedDelightMod.key("main"));
    public static final KeyMapping VIEW_NUTRITION = new KeyMapping("key.renourisheddelight.view_nutrition", InputConstants.KEY_LSHIFT, CATEGORY);

    public static boolean isDown(KeyMapping mapping) {
        if (!mapping.isUnbound()) {
            InputConstants.Key key = InputConstants.getKey(mapping.saveString());
            return switch (key.getType()) {
                case KEYBOARD -> InputConstants.isKeyDown(key.getValue());
                // SDL mouse buttons start at 1 and are reported as a bit mask
                case MOUSE -> (SDLMouse.nSDL_GetMouseState(0L, 0L) & (1 << (key.getValue() - 1))) != 0;
            };
        }
        return false;
    }
}
