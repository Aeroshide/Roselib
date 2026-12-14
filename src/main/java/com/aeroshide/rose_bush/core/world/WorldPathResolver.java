package com.aeroshide.rose_bush.core.world;

import com.aeroshide.rose_bush.api.compat.ServerCompat;
import net.minecraft.server.MinecraftServer;

import java.nio.file.Path;
import java.nio.file.Paths;

public final class WorldPathResolver {
    private WorldPathResolver() {
    }

    public static void validateRelativePath(String relativePath) {
        if (relativePath == null || relativePath.trim().isEmpty()) {
            throw new IllegalArgumentException("World config relative path cannot be null or empty");
        }
        Path parsed = Paths.get(relativePath);
        if (parsed.isAbsolute()) {
            throw new IllegalArgumentException("World config path must be relative: " + relativePath);
        }
        Path base = Paths.get(".").toAbsolutePath().normalize();
        Path resolved = base.resolve(parsed).normalize();
        if (!resolved.startsWith(base)) {
            throw new IllegalArgumentException("World config path escapes world directory: " + relativePath);
        }
    }

    public static Path resolveSafePath(MinecraftServer server, String relativePath) {
        return resolveSafePath(ServerCompat.getWorldDir(server), relativePath);
    }

    public static Path resolveSafePath(Path worldDir, String relativePath) {
        if (worldDir == null) {
            throw new IllegalArgumentException("worldDir cannot be null");
        }
        validateRelativePath(relativePath);
        Path normalizedBase = worldDir.toAbsolutePath().normalize();
        Path resolved = normalizedBase.resolve(relativePath).normalize();
        if (!resolved.startsWith(normalizedBase)) {
            throw new IllegalArgumentException("World config path escapes world directory: " + relativePath);
        }
        return resolved;
    }
}
