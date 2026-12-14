package com.aeroshide.rose_bush.fabric;

import com.aeroshide.rose_bush.api.persistence.world.WorldConfig;
import com.aeroshide.rose_bush.api.persistence.world.WorldConfigRegistry;
import com.aeroshide.rose_bush.core.world.WorldConfigImpl;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;

public final class WorldLifecycleHooks {
    private static boolean initialized = false;

    private WorldLifecycleHooks() {
    }

    public static synchronized void init() {
        if (initialized) {
            return;
        }
        initialized = true;

        ServerLifecycleEvents.SERVER_STARTED.register(new ServerLifecycleEvents.ServerStarted() {
            @Override
            public void onServerStarted(MinecraftServer server) {
                for (WorldConfig config : WorldConfigRegistry.getAll()) {
                    if (!(config instanceof WorldConfigImpl) || !((WorldConfigImpl) config).isLoaded(server)) {
                        config.load(server);
                    }
                }
            }
        });

        ServerLifecycleEvents.SERVER_STOPPING.register(new ServerLifecycleEvents.ServerStopping() {
            @Override
            public void onServerStopping(MinecraftServer server) {
                for (WorldConfig config : WorldConfigRegistry.getAll()) {
                    if (config instanceof WorldConfigImpl && ((WorldConfigImpl) config).isLoaded(server)) {
                        config.save(server);
                    }
                }
            }
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(new ServerLifecycleEvents.ServerStopped() {
            @Override
            public void onServerStopped(MinecraftServer server) {
                for (WorldConfig config : WorldConfigRegistry.getAll()) {
                    if (config instanceof WorldConfigImpl) {
                        ((WorldConfigImpl) config).evict(server);
                    }
                }
            }
        });
    }
}
