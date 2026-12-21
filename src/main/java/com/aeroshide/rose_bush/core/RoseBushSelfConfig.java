package com.aeroshide.rose_bush.core;

import com.aeroshide.rose_bush.api.persistence.config.RoseOption;
import com.aeroshide.rose_bush.api.persistence.config.Config;
import com.aeroshide.rose_bush.api.persistence.config.builders.RoseConfigBuilder;
import com.aeroshide.rose_bush.core.networking.RoseUpdateManager;

import java.util.function.Consumer;

public final class RoseBushSelfConfig {
    public enum OptionsButtonMode {
        ALWAYS,
        HIDDEN
    }

    public static RoseOption<OptionsButtonMode> OPTIONS_BUTTON;
    public static RoseOption<Boolean> CHECK_FOR_UPDATES;
    public static Config CONFIG;

    private static boolean initialized = false;

    private RoseBushSelfConfig() {
    }

    public static synchronized void init() {
        if (initialized) {
            return;
        }
        RoseConfigBuilder builder = Config.builder("rose_bush").dataVersion(1);
        OPTIONS_BUTTON = builder.enumOption("optionsButton", OptionsButtonMode.class, OptionsButtonMode.ALWAYS).register();
        CHECK_FOR_UPDATES = builder.booleanOption("checkForUpdates", false)
                .onChange(new Consumer<Boolean>() {
                    @Override
                    public void accept(Boolean enabled) {
                        if (Boolean.TRUE.equals(enabled)) {
                            RoseUpdateManager.refreshAllAsync();
                        }
                    }
                })
                .register();
        CONFIG = builder.buildAndRegister();
        initialized = true;
    }

    public static boolean shouldShowOptionsButton() {
        return !initialized || OPTIONS_BUTTON == null || OPTIONS_BUTTON.get() != OptionsButtonMode.HIDDEN;
    }

    public static boolean isUpdateCheckEnabled() {
        return initialized && CHECK_FOR_UPDATES != null && Boolean.TRUE.equals(CHECK_FOR_UPDATES.get());
    }
}
