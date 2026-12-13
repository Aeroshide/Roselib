package com.aeroshide.rose_bush.fabric;

import com.aeroshide.rose_bush.api.ModPlatform;
import com.aeroshide.rose_bush.core.RoseBushSelfConfig;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

public final class RoseBushPreLaunch implements PreLaunchEntrypoint {
    @Override
    public void onPreLaunch() {
        ModPlatform.bindBridge(new FabricPlatform());
        RoseBushSelfConfig.init();
    }
}
