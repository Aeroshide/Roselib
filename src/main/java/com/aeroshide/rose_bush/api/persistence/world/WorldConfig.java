package com.aeroshide.rose_bush.api.persistence.world;

import com.aeroshide.rose_bush.api.persistence.world.builders.WorldConfigBuilder;
import com.aeroshide.rose_bush.core.world.WorldConfigBuilderImpl;
import net.minecraft.server.MinecraftServer;

import java.nio.file.Path;
import java.util.Collection;
import java.util.Optional;

public interface WorldConfig {
    static WorldConfigBuilder builder(String modId) {
        return new WorldConfigBuilderImpl(modId);
    }

    String getModId();

    String getRelativePath();

    int getDataVersion();

    Path resolvePath(MinecraftServer server);

    Collection<WorldOption<?>> getOptions();

    Optional<WorldOption<?>> getOption(String id);

    void load(MinecraftServer server);

    void save(MinecraftServer server);

    void reload(MinecraftServer server);

    void resetAll(MinecraftServer server);
}
