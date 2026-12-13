package com.aeroshide.rose_bush.api.persistence.config.builders;

import com.aeroshide.rose_bush.api.persistence.config.EnforceBounds;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;

public interface NumberOptionBuilder<N extends Number> extends OptionBuilder<N> {
    NumberOptionBuilder<N> bounds(N min, N max);

    NumberOptionBuilder<N> enforceBounds(EnforceBounds enforce);

    NumberOptionBuilder<N> step(N step);

    NumberOptionBuilder<N> slider();

    NumberOptionBuilder<N> textField();

    @Override
    NumberOptionBuilder<N> category(String category);

    @Override
    NumberOptionBuilder<N> nameKey(String key);

    @Override
    NumberOptionBuilder<N> descriptionKey(String key);

    @Override
    NumberOptionBuilder<N> hidden();

    @Override
    NumberOptionBuilder<N> valueText(Function<N, String> formatter);

    @Override
    NumberOptionBuilder<N> visibleWhen(BooleanSupplier predicate);

    @Override
    NumberOptionBuilder<N> onChange(Consumer<N> listener);
}
