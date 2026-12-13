package com.aeroshide.rose_bush.core.networking;

import com.aeroshide.rose_bush.api.ModPlatform;
import com.aeroshide.rose_bush.api.networking.updater.UpdateContext;
import com.aeroshide.rose_bush.api.networking.updater.UpdateProvider;
import com.aeroshide.rose_bush.api.networking.updater.UpdateResult;
import com.aeroshide.rose_bush.core.LogManager;
import com.aeroshide.rose_bush.core.RoseBushSelfConfig;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

public final class RoseUpdateManager {
    private static final Map<String, UpdateProvider> PROVIDERS = new ConcurrentHashMap<String, UpdateProvider>();
    private static final Map<String, UpdateResult> CACHE = new ConcurrentHashMap<String, UpdateResult>();
    private static volatile boolean initialRefreshStarted = false;
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(new ThreadFactory() {
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "RoseBush-UpdateChecker");
            t.setDaemon(true);
            return t;
        }
    });

    private RoseUpdateManager() {
    }

    public static void register(final String modId, final UpdateProvider provider) {
        if (modId == null || provider == null) {
            throw new IllegalArgumentException("modId and provider cannot be null");
        }
        PROVIDERS.put(modId, provider);
        if (initialRefreshStarted && RoseBushSelfConfig.isUpdateCheckEnabled()) {
            EXECUTOR.submit(new Runnable() {
                @Override
                public void run() {
                    runSingleCheck(modId, provider);
                }
            });
        }
    }

    public static Optional<UpdateResult> getCachedResult(String modId) {
        return Optional.ofNullable(CACHE.get(modId));
    }

    public static void refreshAllAsync() {
        initialRefreshStarted = true;
        if (!RoseBushSelfConfig.isUpdateCheckEnabled()) {
            return;
        }
        for (final Map.Entry<String, UpdateProvider> entry : PROVIDERS.entrySet()) {
            EXECUTOR.submit(new Runnable() {
                @Override
                public void run() {
                    runSingleCheck(entry.getKey(), entry.getValue());
                }
            });
        }
    }

    private static void runSingleCheck(String modId, UpdateProvider provider) {
        try {
            String currentVersion = ModPlatform.getModVersion(modId).orElse("0.0.0");
            UpdateContext ctx = new UpdateContext(
                    modId,
                    currentVersion,
                    ModPlatform.getMinecraftVersion(),
                    ModPlatform.getLoaderName()
            );
            UpdateResult result = provider.check(ctx);
            if (result != null) {
                CACHE.put(modId, result);
            }
        } catch (Throwable t) {
            LogManager.LOGGER.debug("Update check failed for {}: {}", modId, t.getMessage());
        }
    }
}
