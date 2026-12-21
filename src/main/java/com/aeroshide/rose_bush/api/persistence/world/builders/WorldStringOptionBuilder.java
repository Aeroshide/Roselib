package com.aeroshide.rose_bush.api.persistence.world.builders;

import net.minecraft.server.MinecraftServer;

import java.util.function.BiConsumer;

public interface WorldStringOptionBuilder extends WorldOptionBuilder<String> {
    WorldStringOptionBuilder maxChars(int maxChars);

    @Override
    WorldStringOptionBuilder onChange(BiConsumer<MinecraftServer, String> listener);
}
