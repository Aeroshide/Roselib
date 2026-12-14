package com.aeroshide.rose_bush.api.compat;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;

import java.nio.file.Path;

//? if >=1.16 {
import net.minecraft.world.level.storage.LevelResource;
//?} else {
/*import net.minecraft.world.level.dimension.DimensionType;
*///?}

public final class ServerCompat {
    private ServerCompat() {
    }

    public static Path getWorldDir(MinecraftServer server) {
        if (server == null) {
            throw new IllegalArgumentException("server cannot be null");
        }
        //? if >=1.16 {
        return server.getWorldPath(LevelResource.ROOT);
        //?} else {
        /*return server.getLevel(DimensionType.OVERWORLD).getLevelStorage().getFolder().toPath();
        *///?}
    }

    public static MinecraftServer getServer(Entity entity) {
        if (entity == null) {
            return null;
        }
        //? if >=1.20 {
        return entity.level().getServer();
        //?} else {
        /*return entity.level.getServer();
        *///?}
    }
}
