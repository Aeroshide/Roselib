package com.aeroshide.rose_bush.api.persistence.config;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class RoseConfigRegistry {
    private static final Map<String, Config> CONFIGS = new ConcurrentHashMap<String, Config>();

    private RoseConfigRegistry() {
    }

    public static void registerInternal(Config config) {
        if (config == null) {
            throw new IllegalArgumentException("config cannot be null");
        }
        String modId = config.getModId();
        Config existing = CONFIGS.putIfAbsent(modId, config);
        if (existing != null) {
            throw new IllegalStateException("RoseConfig already registered for mod: " + modId);
        }
    }

    public static Optional<Config> get(String modId) {
        return Optional.ofNullable(CONFIGS.get(modId));
    }

    public static Collection<Config> getAll() {
        return Collections.unmodifiableCollection(CONFIGS.values());
    }

    public static Optional<Object> getValue(String modId, String optionId) {
        Config config = CONFIGS.get(modId);
        if (config == null) {
            return Optional.empty();
        }
        Optional<RoseOption<?>> option = config.getOption(optionId);
        return option.map(RoseOption::get);
    }

    public static boolean setValue(String modId, String optionId, Object value) {
        Config config = CONFIGS.get(modId);
        if (config == null) {
            return false;
        }
        Optional<RoseOption<?>> option = config.getOption(optionId);
        if (!option.isPresent()) {
            return false;
        }
        option.get().setUnsafely(value);
        return true;
    }
}
