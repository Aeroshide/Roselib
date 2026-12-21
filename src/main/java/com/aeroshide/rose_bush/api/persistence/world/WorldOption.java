package com.aeroshide.rose_bush.api.persistence.world;

import net.minecraft.server.MinecraftServer;

public interface WorldOption<T> {
    String getId();

    String getModId();

    Class<T> getType();

    T get(MinecraftServer server);

    void set(MinecraftServer server, T value);

    void setUnsafely(MinecraftServer server, Object value);

    T getDefault();

    boolean isDefault(MinecraftServer server);

    void reset(MinecraftServer server);
}
