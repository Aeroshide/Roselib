package com.aeroshide.rose_bush.core.config;

import com.aeroshide.rose_bush.api.persistence.config.RoseOption;
import com.aeroshide.rose_bush.api.persistence.config.dto.RoseConfigMetadata;
import com.aeroshide.rose_bush.api.ModPlatform;
import com.aeroshide.rose_bush.core.option.AbstractOptionImpl;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public final class ConfigSerializer {
    public static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .serializeNulls()
            .create();

    private ConfigSerializer() {
    }

    public static boolean load(RoseConfig config) {
        Path path = config.getConfigPath();
        if (!Files.exists(path)) {
            return true;
        }
        try (Reader reader = new InputStreamReader(Files.newInputStream(path), StandardCharsets.UTF_8)) {
            JsonObject root = GSON.fromJson(reader, JsonObject.class);
            if (root == null) {
                return true;
            }
            RoseConfigMetadata metadata = extractMetadata(root);
            config.fireOnLoad(root, metadata);
            for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
                RoseOption<?> rawOption = config.getOptionMap().get(entry.getKey());
                if (rawOption instanceof AbstractOptionImpl<?>) {
                    try {
                        ((AbstractOptionImpl<?>) rawOption).fromJson(entry.getValue());
                    } catch (Exception e) {
                        ConfigErrorHandler.notifyLoadError(config.getModId(), e);
                    }
                }
            }
            return true;
        } catch (Exception e) {
            ConfigErrorHandler.notifyLoadError(config.getModId(), e);
            return false;
        }
    }

    public static void save(RoseConfig config) {
        Path path = config.getConfigPath();
        try {
            Path parent = path.getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }
            JsonObject body = new JsonObject();
            for (Map.Entry<String, RoseOption<?>> entry : config.getOptionMap().entrySet()) {
                RoseOption<?> rawOption = entry.getValue();
                if (rawOption instanceof AbstractOptionImpl<?>) {
                    JsonElement value = ((AbstractOptionImpl<?>) rawOption).toJson();
                    if (value != null) {
                        body.add(entry.getKey(), value);
                    }
                }
            }
            config.fireOnSave(body);
            JsonObject withMeta = wrapWithMetadata(config, body);
            byte[] bytes = GSON.toJson(withMeta).getBytes(StandardCharsets.UTF_8);
            Files.write(path, bytes);
        } catch (Exception e) {
            ConfigErrorHandler.notifySaveError(config.getModId(), e);
        }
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

    private static JsonObject wrapWithMetadata(RoseConfig config, JsonObject body) throws IOException {
        JsonObject result = new JsonObject();
        String apiVersion = ModPlatform.getModVersion("rose_bush").orElse("2.0.0");
        String modVersion = ModPlatform.getModVersion(config.getModId()).orElse("unknown");
        result.add(".apiVersion", new JsonPrimitive(apiVersion));
        result.add(".modVersion", new JsonPrimitive(modVersion));
        result.add(".dataVersion", new JsonPrimitive(config.getDataVersion()));

        for (Map.Entry<String, JsonElement> entry : body.entrySet()) {
            String key = entry.getKey();
            if (key.startsWith(".")) {
                throw new IOException("Invalid config entry starting with '.': " + key);
            }
            result.add(key, entry.getValue());
        }
        return result;
    }
}
