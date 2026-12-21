package com.aeroshide.rose_bush.api.persistence.world.builders;

import com.aeroshide.rose_bush.api.persistence.config.EnforceBounds;
import net.minecraft.server.MinecraftServer;

import java.util.function.BiConsumer;

public interface WorldNumberOptionBuilder<N extends Number> extends WorldOptionBuilder<N> {
    WorldNumberOptionBuilder<N> bounds(N min, N max);

    WorldNumberOptionBuilder<N> enforceBounds(EnforceBounds enforce);

    WorldNumberOptionBuilder<N> step(N step);

    @Override
    WorldNumberOptionBuilder<N> onChange(BiConsumer<MinecraftServer, N> listener);
}
