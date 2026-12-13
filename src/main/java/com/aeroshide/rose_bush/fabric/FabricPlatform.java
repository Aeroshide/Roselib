package com.aeroshide.rose_bush.fabric;

import com.aeroshide.rose_bush.core.dto.ModInfo;
import com.aeroshide.rose_bush.core.Platform;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.fabricmc.loader.api.metadata.Person;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class FabricPlatform implements Platform {
    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public Optional<String> getModVersion(String modId) {
        Optional<ModContainer> mod = FabricLoader.getInstance().getModContainer(modId);
        if (!mod.isPresent()) {
            return Optional.empty();
        }
        return Optional.of(mod.get().getMetadata().getVersion().getFriendlyString());
    }

    @Override
    public Optional<String> getModName(String modId) {
        Optional<ModContainer> mod = FabricLoader.getInstance().getModContainer(modId);
        if (!mod.isPresent()) {
            return Optional.empty();
        }
        return Optional.of(mod.get().getMetadata().getName());
    }

    @Override
    public Optional<ModInfo> getModInfo(String modId) {
        Optional<ModContainer> containerOpt = FabricLoader.getInstance().getModContainer(modId);
        if (!containerOpt.isPresent()) {
            return Optional.empty();
        }
        final ModContainer container = containerOpt.get();
        final ModMetadata meta = container.getMetadata();
        List<ModInfo.Author> authors = new ArrayList<ModInfo.Author>();
        for (Person person : meta.getAuthors()) {
            String homepage = person.getContact().get("homepage").orElse(null);
            authors.add(new ModInfo.Author(person.getName(), homepage));
        }
        ModInfo.IconOpener iconOpener = new ModInfo.IconOpener() {
            @Override
            public Optional<InputStream> open(int size) throws IOException {
                Optional<String> iconRel = meta.getIconPath(size);
                if (!iconRel.isPresent()) {
                    return Optional.empty();
                }
                Optional<Path> iconPath = container.findPath(iconRel.get());
                if (!iconPath.isPresent()) {
                    return Optional.empty();
                }
                return Optional.of(Files.newInputStream(iconPath.get()));
            }
        };
        return Optional.of(new ModInfo(
                meta.getId(),
                meta.getName(),
                meta.getVersion().getFriendlyString(),
                meta.getDescription(),
                authors,
                iconOpener
        ));
    }

    @Override
    public Path getConfigDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public Path getGameDir() {
        return FabricLoader.getInstance().getGameDir();
    }

    @Override
    public boolean isClient() {
        return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public String getMinecraftVersion() {
        return this.getModVersion("minecraft").orElse("unknown");
    }

    @Override
    public String getLoaderName() {
        return "fabric";
    }
}
