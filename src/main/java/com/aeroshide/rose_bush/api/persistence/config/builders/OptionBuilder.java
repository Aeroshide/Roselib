package com.aeroshide.rose_bush.api.persistence.config.builders;

import com.aeroshide.rose_bush.api.persistence.config.RoseOption;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;

public interface OptionBuilder<T> {
    OptionBuilder<T> category(String category);

    OptionBuilder<T> nameKey(String key);

    OptionBuilder<T> descriptionKey(String key);

    OptionBuilder<T> hidden();

    OptionBuilder<T> valueText(Function<T, String> formatter);

    OptionBuilder<T> visibleWhen(BooleanSupplier predicate);

    OptionBuilder<T> onChange(Consumer<T> listener);

    RoseOption<T> register();
}
