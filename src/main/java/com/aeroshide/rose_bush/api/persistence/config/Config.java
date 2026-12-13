package com.aeroshide.rose_bush.api.persistence.config;

import com.aeroshide.rose_bush.api.persistence.config.builders.RoseConfigBuilder;
import com.aeroshide.rose_bush.core.config.ConfigBuilder;

import java.nio.file.Path;
import java.util.Collection;
import java.util.Optional;

public interface Config {
    static RoseConfigBuilder builder(String modId) {
        return new ConfigBuilder(modId);
    }

    String getModId();

    Path getConfigPath();

    int getDataVersion();

    boolean hasConfigScreen();

    boolean isScreenAvailable();

    Collection<RoseOption<?>> getOptions();

    Optional<RoseOption<?>> getOption(String id);

    boolean isCategoryVisible(String category);

    void load();

    void save();

    void reload();

    void resetAll();
}
