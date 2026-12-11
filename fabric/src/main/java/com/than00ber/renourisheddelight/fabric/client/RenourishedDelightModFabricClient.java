package com.than00ber.renourisheddelight.fabric.client;

import com.than00ber.renourisheddelight.RenourishedDelightMod;
import com.than00ber.renourisheddelight.client.KeyBindings;
import dev.architectury.registry.client.keymappings.KeyMappingRegistry;
import net.fabricmc.api.ClientModInitializer;

public final class RenourishedDelightModFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        KeyMappingRegistry.register(KeyBindings.VIEW_NUTRITION);
        RenourishedDelightMod.initClient();
    }
}
