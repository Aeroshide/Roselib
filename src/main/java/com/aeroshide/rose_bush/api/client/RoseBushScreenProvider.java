package com.aeroshide.rose_bush.api.client;

import net.minecraft.client.gui.screens.Screen;

public interface RoseBushScreenProvider {
    Screen createConfigScreen(Screen parent);

    default boolean isAvailable() {
        return true;
    }
}
