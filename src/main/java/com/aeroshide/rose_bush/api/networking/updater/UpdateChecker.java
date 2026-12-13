package com.aeroshide.rose_bush.api.networking.updater;

import com.aeroshide.rose_bush.core.networking.RoseUpdateManager;

import java.util.Optional;

public final class UpdateChecker {
    private UpdateChecker() {
    }

    public static void register(String modId, UpdateProvider provider) {
        RoseUpdateManager.register(modId, provider);
    }

    public static Optional<UpdateResult> getCachedResult(String modId) {
        return RoseUpdateManager.getCachedResult(modId);
    }

    public static void refreshAllAsync() {
        RoseUpdateManager.refreshAllAsync();
    }
}
