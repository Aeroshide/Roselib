package com.aeroshide.rose_bush.api.persistence.world.builders;

import com.aeroshide.rose_bush.api.persistence.world.WorldOption;
import net.minecraft.server.MinecraftServer;

import java.util.function.BiConsumer;

public interface WorldOptionBuilder<T> {
    WorldOptionBuilder<T> onChange(BiConsumer<MinecraftServer, T> listener);

    WorldOption<T> register();
}
