package com.aeroshide.rose_bush.api.persistence.world;

import net.minecraft.server.MinecraftServer;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class WorldConfigRegistry {
    private static final Map<String, WorldConfig> CONFIGS = new ConcurrentHashMap<String, WorldConfig>();

    private WorldConfigRegistry() {
    }

    public static void registerInternal(WorldConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("config cannot be null");
        }
        String modId = config.getModId();
        WorldConfig existing = CONFIGS.putIfAbsent(modId, config);
        if (existing != null) {
            throw new IllegalStateException("WorldConfig already registered for mod: " + modId);
        }
    }

    public static Optional<WorldConfig> get(String modId) {
        return Optional.ofNullable(CONFIGS.get(modId));
    }

    public static Collection<WorldConfig> getAll() {
        return Collections.unmodifiableCollection(CONFIGS.values());
    }

    public static Optional<Object> getValue(MinecraftServer server, String modId, String optionId) {
        WorldConfig config = CONFIGS.get(modId);
        if (config == null) {
            return Optional.empty();
        }
        Optional<WorldOption<?>> option = config.getOption(optionId);
        if (!option.isPresent()) {
            return Optional.empty();
        }
        return Optional.ofNullable(option.get().get(server));
    }

    public static boolean setValue(MinecraftServer server, String modId, String optionId, Object value) {
        WorldConfig config = CONFIGS.get(modId);
        if (config == null) {
            return false;
        }
        Optional<WorldOption<?>> option = config.getOption(optionId);
        if (!option.isPresent()) {
            return false;
        }
        option.get().setUnsafely(server, value);
        return true;
    }
}
