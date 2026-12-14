package com.aeroshide.rose_bush.core.world;

import com.aeroshide.rose_bush.api.persistence.config.dto.RoseConfigMetadata;
import com.aeroshide.rose_bush.api.persistence.world.WorldConfig;
import com.aeroshide.rose_bush.api.persistence.world.WorldOption;
import com.google.gson.JsonObject;
import net.minecraft.server.MinecraftServer;

import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class WorldConfigImpl implements WorldConfig {
    private final String modId;
    private final String relativePath;
    private final int dataVersion;
    private final BiConsumer<JsonObject, RoseConfigMetadata> onLoad;
    private final Consumer<JsonObject> onSave;
    private final Map<String, WorldOptionSpec<?>> specs;
    private final Map<String, WorldOption<?>> publicOptions;
    private final Map<MinecraftServer, Map<String, Object>> serverStates =
            Collections.synchronizedMap(new IdentityHashMap<MinecraftServer, Map<String, Object>>());

    public WorldConfigImpl(
            String modId,
            String relativePath,
            int dataVersion,
            BiConsumer<JsonObject, RoseConfigMetadata> onLoad,
            Consumer<JsonObject> onSave,
            Map<String, WorldOptionSpec<?>> specs
    ) {
        this.modId = modId;
        this.relativePath = relativePath;
        this.dataVersion = dataVersion;
        this.onLoad = onLoad;
        this.onSave = onSave;
        Map<String, WorldOptionSpec<?>> specCopy = new LinkedHashMap<String, WorldOptionSpec<?>>(specs);
        Map<String, WorldOption<?>> optCopy = new LinkedHashMap<String, WorldOption<?>>();
        for (Map.Entry<String, WorldOptionSpec<?>> entry : specCopy.entrySet()) {
            entry.getValue().bindOwner(this);
            optCopy.put(entry.getKey(), entry.getValue());
        }
        this.specs = Collections.unmodifiableMap(specCopy);
        this.publicOptions = Collections.unmodifiableMap(optCopy);
    }

    @Override
    public String getModId() {
        return this.modId;
    }

    @Override
    public String getRelativePath() {
        return this.relativePath;
    }

    @Override
    public int getDataVersion() {
        return this.dataVersion;
    }

    @Override
    public Path resolvePath(MinecraftServer server) {
        return WorldPathResolver.resolveSafePath(server, this.relativePath);
    }

    @Override
    public Collection<WorldOption<?>> getOptions() {
        return this.publicOptions.values();
    }

    @Override
    public Optional<WorldOption<?>> getOption(String id) {
        return Optional.ofNullable(this.publicOptions.get(id));
    }

    @Override
    public void load(MinecraftServer server) {
        if (server == null) {
            throw new IllegalArgumentException("server cannot be null");
        }
        Map<String, Object> state = createDefaultState();
        this.serverStates.put(server, state);
        if (WorldConfigSerializer.load(this, server, state)) {
            this.save(server);
        }
    }

    @Override
    public void save(MinecraftServer server) {
        if (server == null) {
            throw new IllegalArgumentException("server cannot be null");
        }
        Map<String, Object> state = getOrLoadState(server);
        WorldConfigSerializer.save(this, server, state);
    }

    @Override
    public void reload(MinecraftServer server) {
        this.load(server);
    }

    @Override
    public void resetAll(MinecraftServer server) {
        for (WorldOptionSpec<?> spec : this.specs.values()) {
            spec.reset(server);
        }
    }

    public boolean isLoaded(MinecraftServer server) {
        return server != null && this.serverStates.containsKey(server);
    }

    public void evict(MinecraftServer server) {
        if (server != null) {
            this.serverStates.remove(server);
        }
    }

    private Map<String, Object> createDefaultState() {
        Map<String, Object> state = new LinkedHashMap<String, Object>();
        for (Map.Entry<String, WorldOptionSpec<?>> entry : this.specs.entrySet()) {
            state.put(entry.getKey(), validateDefault(entry.getValue()));
        }
        return state;
    }

    private <T> T validateDefault(WorldOptionSpec<T> spec) {
        return spec.validate(spec.getDefault());
    }

    private Map<String, Object> getOrLoadState(MinecraftServer server) {
        if (server == null) {
            throw new IllegalArgumentException("server cannot be null");
        }
        Map<String, Object> state = this.serverStates.get(server);
        if (state == null) {
            this.load(server);
            state = this.serverStates.get(server);
        }
        return state;
    }

    @SuppressWarnings("unchecked")
    <T> T getValue(MinecraftServer server, WorldOptionSpec<T> spec) {
        Map<String, Object> state = getOrLoadState(server);
        synchronized (state) {
            return (T) state.get(spec.getId());
        }
    }

    <T> void setValue(MinecraftServer server, WorldOptionSpec<T> spec, T newValue) {
        Map<String, Object> state = getOrLoadState(server);
        T validated = spec.validate(newValue);
        boolean changed;
        synchronized (state) {
            Object previous = state.put(spec.getId(), validated);
            changed = !Objects.equals(previous, validated);
        }
        if (changed) {
            spec.fireOnChange(server, validated);
        }
    }

    public Map<String, WorldOptionSpec<?>> getSpecMap() {
        return this.specs;
    }

    public void fireOnLoad(JsonObject root, RoseConfigMetadata metadata) {
        if (this.onLoad != null) {
            this.onLoad.accept(root, metadata);
        }
    }

    public void fireOnSave(JsonObject root) {
        if (this.onSave != null) {
            this.onSave.accept(root);
        }
    }
}
