package com.aeroshide.rose_bush.api.persistence.config.builders;

import com.aeroshide.rose_bush.api.persistence.config.dto.RoseConfigMetadata;
import com.aeroshide.rose_bush.api.persistence.config.Config;
import com.google.gson.JsonObject;

import java.lang.reflect.Type;
import java.nio.file.Path;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

public interface RoseConfigBuilder {
    RoseConfigBuilder file(Path path);

    RoseConfigBuilder dataVersion(int version);

    RoseConfigBuilder hasConfigScreen(boolean hasScreen);

    RoseConfigBuilder screenAvailable(BooleanSupplier supplier);

    RoseConfigBuilder onLoad(BiConsumer<JsonObject, RoseConfigMetadata> callback);

    RoseConfigBuilder onSave(Consumer<JsonObject> callback);

    RoseConfigBuilder onScreenClose(Runnable callback);

    RoseConfigBuilder category(String id);

    RoseConfigBuilder category(String id, BooleanSupplier visibleWhen);

    RoseConfigBuilder endCategory();

    OptionBuilder<Boolean> booleanOption(String id, boolean defaultValue);

    OptionBuilder<Boolean> booleanOption(String id, Supplier<Boolean> defaultSupplier);

    NumberOptionBuilder<Short> shortOption(String id, short defaultValue);

    NumberOptionBuilder<Short> shortOption(String id, Supplier<Short> defaultSupplier);

    NumberOptionBuilder<Integer> intOption(String id, int defaultValue);

    NumberOptionBuilder<Integer> intOption(String id, Supplier<Integer> defaultSupplier);

    NumberOptionBuilder<Long> longOption(String id, long defaultValue);

    NumberOptionBuilder<Long> longOption(String id, Supplier<Long> defaultSupplier);

    NumberOptionBuilder<Float> floatOption(String id, float defaultValue);

    NumberOptionBuilder<Float> floatOption(String id, Supplier<Float> defaultSupplier);

    NumberOptionBuilder<Double> doubleOption(String id, double defaultValue);

    NumberOptionBuilder<Double> doubleOption(String id, Supplier<Double> defaultSupplier);

    StringOptionBuilder stringOption(String id, String defaultValue);

    StringOptionBuilder stringOption(String id, Supplier<String> defaultSupplier);

    <E extends Enum<E>> OptionBuilder<E> enumOption(String id, Class<E> enumClass, E defaultValue);

    <E extends Enum<E>> OptionBuilder<E> enumOption(String id, Class<E> enumClass, Supplier<E> defaultSupplier);

    <T> OptionBuilder<T> hiddenOption(String id, Supplier<T> defaultSupplier, Type gsonType);

    Config buildAndRegister();
}
