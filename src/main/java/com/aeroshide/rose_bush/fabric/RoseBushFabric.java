package com.aeroshide.rose_bush.fabric;

import com.aeroshide.rose_bush.api.ModPlatform;
import com.aeroshide.rose_bush.core.RoseBushSelfConfig;
import net.fabricmc.api.ModInitializer;

public final class RoseBushFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        ModPlatform.bindBridge(new FabricPlatform());
        RoseBushSelfConfig.init();
        WorldLifecycleHooks.init();
    }
}
