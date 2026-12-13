package com.aeroshide.rose_bush.core.config;

import com.aeroshide.rose_bush.api.persistence.config.Config;
import com.aeroshide.rose_bush.api.persistence.config.RoseOption;
import com.aeroshide.rose_bush.api.persistence.config.dto.RoseConfigMetadata;
import com.google.gson.JsonObject;

import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public final class RoseConfig implements Config {
    private final String modId;
    private final Path configPath;
    private final int dataVersion;
    private final boolean hasConfigScreen;
    private final BooleanSupplier screenAvailable;
    private final BiConsumer<JsonObject, RoseConfigMetadata> onLoad;
    private final Consumer<JsonObject> onSave;
    private final Runnable onScreenClose;
    private final Map<String, RoseOption<?>> options;
    private final Map<String, BooleanSupplier> categoryVisibility;

    public RoseConfig(
            String modId,
            Path configPath,
            int dataVersion,
            boolean hasConfigScreen,
            BooleanSupplier screenAvailable,
            BiConsumer<JsonObject, RoseConfigMetadata> onLoad,
            Consumer<JsonObject> onSave,
            Runnable onScreenClose,
            Map<String, RoseOption<?>> options,
            Map<String, BooleanSupplier> categoryVisibility
    ) {
        this.modId = modId;
        this.configPath = configPath;
        this.dataVersion = dataVersion;
        this.hasConfigScreen = hasConfigScreen;
        this.screenAvailable = screenAvailable;
        this.onLoad = onLoad;
        this.onSave = onSave;
        this.onScreenClose = onScreenClose;
        this.options = Collections.unmodifiableMap(new LinkedHashMap<String, RoseOption<?>>(options));
        this.categoryVisibility = Collections.unmodifiableMap(new LinkedHashMap<String, BooleanSupplier>(categoryVisibility));
    }

    @Override
    public String getModId() {
        return this.modId;
    }

    @Override
    public Path getConfigPath() {
        return this.configPath;
    }

    @Override
    public int getDataVersion() {
        return this.dataVersion;
    }

    @Override
    public boolean hasConfigScreen() {
        return this.hasConfigScreen;
    }

    @Override
    public boolean isScreenAvailable() {
        return this.screenAvailable == null || this.screenAvailable.getAsBoolean();
    }

    @Override
    public Collection<RoseOption<?>> getOptions() {
        return this.options.values();
    }

    @Override
    public Optional<RoseOption<?>> getOption(String id) {
        return Optional.ofNullable(this.options.get(id));
    }

    @Override
    public boolean isCategoryVisible(String category) {
        if (category == null) {
            return true;
        }
        BooleanSupplier supplier = this.categoryVisibility.get(category);
        return supplier == null || supplier.getAsBoolean();
    }

    @Override
    public void load() {
        ConfigSerializer.load(this);
    }

    @Override
    public void save() {
        ConfigSerializer.save(this);
    }

    @Override
    public void reload() {
        this.load();
    }

    @Override
    public void resetAll() {
        for (RoseOption<?> option : this.options.values()) {
            option.reset();
        }
    }

    public Map<String, RoseOption<?>> getOptionMap() {
        return this.options;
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

    public void fireOnScreenClose() {
        if (this.onScreenClose != null) {
            this.onScreenClose.run();
        }
    }
}
