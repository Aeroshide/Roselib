package com.aeroshide.rose_bush.core.world;

import com.aeroshide.rose_bush.api.ModPlatform;
import com.aeroshide.rose_bush.api.persistence.config.dto.RoseConfigMetadata;
import com.aeroshide.rose_bush.core.config.ConfigErrorHandler;
import com.aeroshide.rose_bush.core.config.ConfigMetadata;
import com.aeroshide.rose_bush.core.config.ConfigSerializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import net.minecraft.server.MinecraftServer;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public final class WorldConfigSerializer {
    private WorldConfigSerializer() {
    }

    public static boolean load(WorldConfigImpl config, MinecraftServer server, Map<String, Object> state) {
        Path path = config.resolvePath(server);
        if (!Files.exists(path)) {
            return true;
        }
        try (Reader reader = new InputStreamReader(Files.newInputStream(path), StandardCharsets.UTF_8)) {
            JsonObject root = ConfigSerializer.GSON.fromJson(reader, JsonObject.class);
            if (root == null) {
                return true;
            }
            RoseConfigMetadata metadata = extractMetadata(root);
            config.fireOnLoad(root, metadata);
            for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
                WorldOptionSpec<?> spec = config.getSpecMap().get(entry.getKey());
                if (spec != null) {
                    try {
                        applyFromJson(spec, entry.getValue(), state);
                    } catch (Exception e) {
                        ConfigErrorHandler.notifyLoadError(config.getModId(), e);
                    }
                }
            }
            return false;
        } catch (Exception e) {
            ConfigErrorHandler.notifyLoadError(config.getModId(), e);
            return false;
        }
    }

    private static <T> void applyFromJson(WorldOptionSpec<T> spec, JsonElement element, Map<String, Object> state) {
        T parsed = spec.fromJson(element);
        if (parsed != null) {
            T validated = spec.validate(parsed);
            synchronized (state) {
                state.put(spec.getId(), validated);
            }
        }
    }

    public static void save(WorldConfigImpl config, MinecraftServer server, Map<String, Object> state) {
        Path path = config.resolvePath(server);
        try {
            Path parent = path.getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }
            JsonObject body = new JsonObject();
            synchronized (state) {
                for (Map.Entry<String, WorldOptionSpec<?>> entry : config.getSpecMap().entrySet()) {
                    JsonElement serialized = serializeValue(entry.getValue(), state.get(entry.getKey()));
                    if (serialized != null) {
                        body.add(entry.getKey(), serialized);
                    }
                }
            }
            config.fireOnSave(body);
            JsonObject withMeta = wrapWithMetadata(config, body);
            byte[] bytes = ConfigSerializer.GSON.toJson(withMeta).getBytes(StandardCharsets.UTF_8);
            Files.write(path, bytes);
        } catch (Exception e) {
            ConfigErrorHandler.notifySaveError(config.getModId(), e);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> JsonElement serializeValue(WorldOptionSpec<T> spec, Object rawValue) {
        return spec.toJson((T) rawValue);
    }

    private static RoseConfigMetadata extractMetadata(JsonObject root) {
        String apiVersion = removeString(root, ".apiVersion");
        String modVersion = removeString(root, ".modVersion");
        int dataVersion = removeInt(root, ".dataVersion");
        return new ConfigMetadata(apiVersion, modVersion, dataVersion);
    }

    private static String removeString(JsonObject obj, String key) {
        if (!obj.has(key)) {
            return null;
        }
        JsonElement el = obj.remove(key);
        if (el != null && el.isJsonPrimitive() && el.getAsJsonPrimitive().isString()) {
            return el.getAsString();
        }
        return null;
    }

    private static int removeInt(JsonObject obj, String key) {
        if (!obj.has(key)) {
            return 0;
        }
        JsonElement el = obj.remove(key);
        if (el != null && el.isJsonPrimitive() && el.getAsJsonPrimitive().isNumber()) {
            return el.getAsInt();
        }
        return 0;
    }

    private static JsonObject wrapWithMetadata(WorldConfigImpl config, JsonObject body) throws IOException {
        JsonObject result = new JsonObject();
        String apiVersion = ModPlatform.getModVersion("rose_bush").orElse("2.0.0");
        String modVersion = ModPlatform.getModVersion(config.getModId()).orElse("unknown");
        result.add(".apiVersion", new JsonPrimitive(apiVersion));
        result.add(".modVersion", new JsonPrimitive(modVersion));
        result.add(".dataVersion", new JsonPrimitive(config.getDataVersion()));

        for (Map.Entry<String, JsonElement> entry : body.entrySet()) {
            String key = entry.getKey();
            if (key.startsWith(".")) {
                throw new IOException("Invalid world config entry starting with '.': " + key);
            }
            result.add(key, entry.getValue());
        }
        return result;
    }
}
