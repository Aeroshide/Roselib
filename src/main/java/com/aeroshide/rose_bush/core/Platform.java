package com.aeroshide.rose_bush.core;

import com.aeroshide.rose_bush.core.dto.ModInfo;

import java.nio.file.Path;
import java.util.Optional;

public interface Platform {
    boolean isModLoaded(String modId);

    Optional<String> getModVersion(String modId);

    Optional<String> getModName(String modId);

    Optional<ModInfo> getModInfo(String modId);

    Path getConfigDir();

    Path getGameDir();

    boolean isClient();

    boolean isDevelopmentEnvironment();

    String getMinecraftVersion();

    String getLoaderName();
}
