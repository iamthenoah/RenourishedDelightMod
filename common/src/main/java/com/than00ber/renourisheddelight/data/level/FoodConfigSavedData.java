package com.than00ber.renourisheddelight.data.level;

import com.than00ber.renourisheddelight.RenourishedDelightMod;
import com.than00ber.renourisheddelight.config.CommonConfiguration;
import com.than00ber.renourisheddelight.config.data.FoodConfig;
import com.than00ber.renourisheddelight.config.data.FoodConfigHolder;
import com.than00ber.renourisheddelight.config.data.FoodItemEntry;
import com.than00ber.renourisheddelight.data.FoodConfigReloadListener;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public final class FoodConfigSavedData extends SavedData implements FoodConfigHolder {

    private static final SavedDataType<FoodConfigSavedData> TYPE = new SavedDataType<>(
            RenourishedDelightMod.key("food_config"),
            () -> new FoodConfigSavedData(new FoodConfig(CommonConfiguration.getInstance().getFoodConfig())),
            CompoundTag.CODEC.xmap(tag -> new FoodConfigSavedData(FoodConfig.load(tag)), data -> data.config.save(new CompoundTag())),
            DataFixTypes.LEVEL);

    private final FoodConfig config;

    private FoodConfigSavedData(FoodConfig config) {
        this.config = config;
        applyPresets();
    }

    public static FoodConfigSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    @Override
    public FoodConfig getFoodConfig() {
        return config;
    }

    @Override
    public void setFoodConfig(FoodConfig updated) {
        config.copyFrom(updated);
        applyPresets();
        setDirty();
    }

    public boolean applyPresets() {
        boolean changed = false;

        for (FoodItemEntry preset : FoodConfigReloadListener.PRESETS) {
            if (FoodItemEntry.get(config.foods, preset.item) == null) {
                config.foods.add(preset.copy());
                changed = true;
            }
        }
        if (changed) setDirty();
        return changed;
    }
}
