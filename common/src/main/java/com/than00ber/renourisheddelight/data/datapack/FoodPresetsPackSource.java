package com.than00ber.renourisheddelight.data.datapack;

import com.than00ber.renourisheddelight.RenourishedDelightMod;
import com.than00ber.renourisheddelight.data.FoodConfigReloadListener;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.*;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;
import org.jetbrains.annotations.NotNull;

import java.net.URI;
import java.net.URL;
import java.nio.file.FileSystemNotFoundException;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

public final class FoodPresetsPackSource implements RepositorySource {

    @Override
    public void loadPacks(Consumer<Pack> consumer) {
        Path root = getPackRoot();

        if (root != null) {
            String location = "mod/" + FoodConfigReloadListener.PRESETS_KEY;
            Component name = Component.translatable("pack." + RenourishedDelightMod.MOD_ID + ".foodpresets");
            PackLocationInfo info = new PackLocationInfo(location, name, PackSource.BUILT_IN, Optional.empty());
            Pack.ResourcesSupplier supplier = getResourcesSupplier(info, root);
            PackSelectionConfig packet = new PackSelectionConfig(false, Pack.Position.TOP, false);
            Pack pack = Pack.readMetaAndCreate(info, supplier, PackType.SERVER_DATA, packet);

            if (pack != null) {
                consumer.accept(pack);
            }
        }
    }

    private Pack.ResourcesSupplier getResourcesSupplier(PackLocationInfo info, Path root) {
        return new Pack.ResourcesSupplier() {
            final PackResources resources = new PathPackResources(info, root);

            @Override
            public @NotNull PackResources openPrimary(PackLocationInfo location) {
                return resources;
            }

            @Override
            public @NotNull PackResources openFull(PackLocationInfo location, Pack.Metadata metadata) {
                return resources;
            }
        };
    }

    private Path getPackRoot() {
        URL url = RenourishedDelightMod.class.getResource("/datapacks/foodpresets/pack.mcmeta");

        if (url == null) return null;

        try {
            URI uri = url.toURI();
            try {
                return Path.of(uri).getParent();
            } catch (FileSystemNotFoundException exception) {
                // the mod is loaded from a jar whose file system isn't open yet
                return FileSystems.newFileSystem(uri, Map.of()).provider().getPath(uri).getParent();
            }
        } catch (Exception exception) {
            RenourishedDelightMod.LOGGER.warn("Failed to resolve built-in pack from URL {}", url, exception);
            return null;
        }
    }
}
