package com.aeroshide.rose_bush.api;

import com.aeroshide.rose_bush.core.Platform;

import java.nio.file.Path;
import java.util.Optional;

public final class ModPlatform {
    private static volatile Platform bridge;

    private ModPlatform() {
    }

    public static void bindBridge(Platform platform) {
        if (platform == null) {
            throw new IllegalArgumentException("platformBridge cannot be null");
        }
        bridge = platform;
    }

    public static Platform getBridge() {
        Platform current = bridge;
        if (current == null) {
            throw new IllegalStateException("ModPlatform has not been initialized by the loader entrypoint.");
        }
        return current;
    }

    public static boolean isModLoaded(String modId) {
        return getBridge().isModLoaded(modId);
    }

    public static Optional<String> getModVersion(String modId) {
        return getBridge().getModVersion(modId);
    }

    public static Optional<String> getModName(String modId) {
        return getBridge().getModName(modId);
    }

    public static Path getConfigDir() {
        return getBridge().getConfigDir();
    }

    public static Path getGameDir() {
        return getBridge().getGameDir();
    }

    public static boolean isClient() {
        return getBridge().isClient();
    }

    public static boolean isDevelopmentEnvironment() {
        return getBridge().isDevelopmentEnvironment();
    }

    public static String getMinecraftVersion() {
        return getBridge().getMinecraftVersion();
    }

    public static String getLoaderName() {
        return getBridge().getLoaderName();
    }
}
