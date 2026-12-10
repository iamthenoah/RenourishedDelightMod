package com.than00ber.renourisheddelight.fabric.mixin;

import com.than00ber.renourisheddelight.data.datapack.FoodPresetsPackSource;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraft.server.packs.repository.ServerPacksSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.Arrays;

@Mixin(PackRepository.class)
public abstract class PackRepositoryMixin {

    // every server data repository (world folders and the new world screen) gets the built-in presets
    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true)
    private static RepositorySource[] renourisheddelight$addFoodPresets(RepositorySource[] sources) {
        if (Arrays.stream(sources).noneMatch(source -> source instanceof ServerPacksSource)) return sources;
        RepositorySource[] extended = Arrays.copyOf(sources, sources.length + 1);
        extended[sources.length] = new FoodPresetsPackSource();
        return extended;
    }
}
