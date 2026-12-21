package com.aeroshide.rose_bush.api.networking.updater;

public final class UpdateContext {
    private final String modId;
    private final String currentVersion;
    private final String minecraftVersion;
    private final String loaderName;

    public UpdateContext(String modId, String currentVersion, String minecraftVersion, String loaderName) {
        this.modId = modId;
        this.currentVersion = currentVersion;
        this.minecraftVersion = minecraftVersion;
        this.loaderName = loaderName;
    }

    public String getModId() {
        return this.modId;
    }

    public String getCurrentVersion() {
        return this.currentVersion;
    }

    public String getMinecraftVersion() {
        return this.minecraftVersion;
    }

    public String getLoaderName() {
        return this.loaderName;
    }
}
