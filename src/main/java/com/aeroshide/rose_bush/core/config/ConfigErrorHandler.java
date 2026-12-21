package com.aeroshide.rose_bush.core.config;

import com.aeroshide.rose_bush.core.LogManager;

public final class ConfigErrorHandler {
    public interface Listener {
        void onLoadError(String modId, Exception exception);

        void onSaveError(String modId, Exception exception);
    }

    private static volatile Listener listener;

    private ConfigErrorHandler() {
    }

    public static void setListener(Listener newListener) {
        listener = newListener;
    }

    public static void notifyLoadError(String modId, Exception exception) {
        LogManager.LOGGER.error("Failed to load config for {}", modId, exception);
        Listener current = listener;
        if (current != null) {
            current.onLoadError(modId, exception);
        }
    }

    public static void notifySaveError(String modId, Exception exception) {
        LogManager.LOGGER.error("Failed to save config for {}", modId, exception);
        Listener current = listener;
        if (current != null) {
            current.onSaveError(modId, exception);
        }
    }
}
