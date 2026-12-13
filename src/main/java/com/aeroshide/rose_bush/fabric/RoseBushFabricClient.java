package com.aeroshide.rose_bush.fabric;

import com.aeroshide.rose_bush.client.GuiCompatAbstraction;
import com.aeroshide.rose_bush.client.toast.ConfigErrorToast;
import com.aeroshide.rose_bush.core.config.ConfigErrorHandler;
import com.aeroshide.rose_bush.core.networking.RoseUpdateManager;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;

public final class RoseBushFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ConfigErrorHandler.setListener(new ConfigErrorHandler.Listener() {
            @Override
            public void onLoadError(final String modId, final Exception exception) {
                showToast("rose_bush.gui.toast.error.load", modId, exception);
            }

            @Override
            public void onSaveError(final String modId, final Exception exception) {
                showToast("rose_bush.gui.toast.error.save", modId, exception);
            }
        });

        RoseUpdateManager.refreshAllAsync();
    }

    private static void showToast(final String key, final String modId, final Exception exception) {
        final Minecraft mc = Minecraft.getInstance();
        if (mc == null) {
            return;
        }
        mc.execute(new Runnable() {
            @Override
            public void run() {
                GuiCompatAbstraction.addToast(mc, new ConfigErrorToast(
                        GuiCompatAbstraction.translatable("rose_bush.gui.toast.error.title"),
                        GuiCompatAbstraction.translatable(key, modId, exception.getClass().getSimpleName())
                ));
            }
        });
    }
}
