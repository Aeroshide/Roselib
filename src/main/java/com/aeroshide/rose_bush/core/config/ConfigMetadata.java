package com.aeroshide.rose_bush.core.config;

import com.aeroshide.rose_bush.api.persistence.config.dto.RoseConfigMetadata;

public final class ConfigMetadata implements RoseConfigMetadata {
    private final String apiVersion;
    private final String modVersion;
    private final int dataVersion;

    public ConfigMetadata(String apiVersion, String modVersion, int dataVersion) {
        this.apiVersion = apiVersion;
        this.modVersion = modVersion;
        this.dataVersion = dataVersion;
    }

    @Override
    public String getApiVersion() {
        return this.apiVersion;
    }

    @Override
    public String getModVersion() {
        return this.modVersion;
    }

    @Override
    public int getDataVersion() {
        return this.dataVersion;
    }
}
