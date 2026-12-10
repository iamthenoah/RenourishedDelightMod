package com.than00ber.renourisheddelight.neoforge.event;

import com.than00ber.renourisheddelight.data.datapack.FoodPresetsPackSource;
import net.minecraft.server.packs.PackType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddPackFindersEvent;

@EventBusSubscriber
public final class RegistryEvent {

    @SubscribeEvent
    public static void onAddPackFindersEvent(AddPackFindersEvent event) {
        if (event.getPackType() == PackType.SERVER_DATA) {
            event.addRepositorySource(new FoodPresetsPackSource());
        }
    }
}