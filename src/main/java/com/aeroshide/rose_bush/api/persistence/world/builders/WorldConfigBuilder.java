package com.aeroshide.rose_bush.api.persistence.world.builders;

import com.aeroshide.rose_bush.api.persistence.config.dto.RoseConfigMetadata;
import com.aeroshide.rose_bush.api.persistence.world.WorldConfig;
import com.google.gson.JsonObject;

import java.lang.reflect.Type;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

public interface WorldConfigBuilder {
    WorldConfigBuilder file(String relativePath);

    WorldConfigBuilder dataVersion(int version);

    WorldConfigBuilder onLoad(BiConsumer<JsonObject, RoseConfigMetadata> callback);

    WorldConfigBuilder onSave(Consumer<JsonObject> callback);

    WorldOptionBuilder<Boolean> booleanOption(String id, boolean defaultValue);

    WorldOptionBuilder<Boolean> booleanOption(String id, Supplier<Boolean> defaultSupplier);

    WorldNumberOptionBuilder<Short> shortOption(String id, short defaultValue);

    WorldNumberOptionBuilder<Short> shortOption(String id, Supplier<Short> defaultSupplier);

    WorldNumberOptionBuilder<Integer> intOption(String id, int defaultValue);

    WorldNumberOptionBuilder<Integer> intOption(String id, Supplier<Integer> defaultSupplier);

    WorldNumberOptionBuilder<Long> longOption(String id, long defaultValue);

    WorldNumberOptionBuilder<Long> longOption(String id, Supplier<Long> defaultSupplier);

    WorldNumberOptionBuilder<Float> floatOption(String id, float defaultValue);

    WorldNumberOptionBuilder<Float> floatOption(String id, Supplier<Float> defaultSupplier);

    WorldNumberOptionBuilder<Double> doubleOption(String id, double defaultValue);

    WorldNumberOptionBuilder<Double> doubleOption(String id, Supplier<Double> defaultSupplier);

    WorldStringOptionBuilder stringOption(String id, String defaultValue);

    WorldStringOptionBuilder stringOption(String id, Supplier<String> defaultSupplier);

    <E extends Enum<E>> WorldOptionBuilder<E> enumOption(String id, Class<E> enumClass, E defaultValue);

    <E extends Enum<E>> WorldOptionBuilder<E> enumOption(String id, Class<E> enumClass, Supplier<E> defaultSupplier);

    <T> WorldOptionBuilder<T> hiddenOption(String id, Supplier<T> defaultSupplier, Type gsonType);

    WorldConfig buildAndRegister();
}
