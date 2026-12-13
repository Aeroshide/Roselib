package com.aeroshide.rose_bush.core.option;

import com.aeroshide.rose_bush.api.persistence.config.RoseOption;
import com.google.gson.JsonElement;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public abstract class AbstractOptionImpl<T> implements RoseOption<T> {
    private final String id;
    private final String modId;
    private final String category;
    private final Class<T> type;
    private final Supplier<T> defaultSupplier;
    private final boolean hidden;
    private final String nameKey;
    private final String descriptionKey;
    private final Function<T, String> valueTextFormatter;
    private final BooleanSupplier visibleWhen;
    private final Consumer<T> onChange;
    protected T value;

    protected AbstractOptionImpl(
            String id,
            String modId,
            String category,
            Class<T> type,
            Supplier<T> defaultSupplier,
            boolean hidden,
            String nameKey,
            String descriptionKey,
            Function<T, String> valueTextFormatter,
            BooleanSupplier visibleWhen,
            Consumer<T> onChange
    ) {
        this.id = id;
        this.modId = modId;
        this.category = category;
        this.type = type;
        this.defaultSupplier = defaultSupplier;
        this.hidden = hidden;
        this.nameKey = nameKey != null ? nameKey : ("rose_bush.config." + modId + ".option." + id);
        this.descriptionKey = descriptionKey != null ? descriptionKey : (this.nameKey + ".description");
        this.valueTextFormatter = valueTextFormatter;
        this.visibleWhen = visibleWhen;
        this.onChange = onChange;
        this.value = defaultSupplier.get();
    }

    @Override
    public String getId() {
        return this.id;
    }

    @Override
    public String getModId() {
        return this.modId;
    }

    @Override
    public String getCategory() {
        return this.category;
    }

    @Override
    public Class<T> getType() {
        return this.type;
    }

    @Override
    public T get() {
        return this.value;
    }

    @Override
    public void set(T newValue) {
        T validated = this.validate(newValue);
        boolean changed = !Objects.equals(this.value, validated);
        this.value = validated;
        if (changed && this.onChange != null) {
            this.onChange.accept(validated);
        }
    }

    @SuppressWarnings("unchecked")
    @Override
    public void setUnsafely(Object value) {
        this.set((T) value);
    }

    @Override
    public T getDefault() {
        return this.defaultSupplier.get();
    }

    @Override
    public boolean isDefault() {
        return Objects.equals(this.value, this.getDefault());
    }

    @Override
    public void reset() {
        this.set(this.getDefault());
    }

    @Override
    public boolean isHidden() {
        return this.hidden;
    }

    @Override
    public boolean isVisible() {
        return !this.hidden && (this.visibleWhen == null || this.visibleWhen.getAsBoolean());
    }

    @Override
    public String getNameKey() {
        return this.nameKey;
    }

    @Override
    public String getDescriptionKey() {
        return this.descriptionKey;
    }

    @Override
    public String formatValue() {
        if (this.valueTextFormatter != null) {
            return this.valueTextFormatter.apply(this.value);
        }
        return this.value != null ? this.value.toString() : "";
    }

    public boolean hasCustomValueFormatter() {
        return this.valueTextFormatter != null;
    }

    protected T validate(T candidate) {
        return candidate;
    }

    public abstract void fromJson(JsonElement element);

    public abstract JsonElement toJson();
}
