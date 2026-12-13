package com.aeroshide.rose_bush.api.persistence.config.builders;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;

public interface StringOptionBuilder extends OptionBuilder<String> {
    StringOptionBuilder maxChars(int maxChars);

    @Override
    StringOptionBuilder category(String category);

    @Override
    StringOptionBuilder nameKey(String key);

    @Override
    StringOptionBuilder descriptionKey(String key);

    @Override
    StringOptionBuilder hidden();

    @Override
    StringOptionBuilder valueText(Function<String, String> formatter);

    @Override
    StringOptionBuilder visibleWhen(BooleanSupplier predicate);

    @Override
    StringOptionBuilder onChange(Consumer<String> listener);
}
