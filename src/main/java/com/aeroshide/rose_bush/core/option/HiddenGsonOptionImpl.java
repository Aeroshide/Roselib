package com.aeroshide.rose_bush.core.option;

import com.aeroshide.rose_bush.core.config.ConfigSerializer;
import com.google.gson.JsonElement;

import java.lang.reflect.Type;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public final class HiddenGsonOptionImpl<T> extends AbstractOptionImpl<T> {
    private final Type gsonType;

    @SuppressWarnings("unchecked")
    public HiddenGsonOptionImpl(
            String id,
            String modId,
            String category,
            Supplier<T> defaultSupplier,
            Type gsonType,
            String nameKey,
            String descriptionKey,
            Function<T, String> valueTextFormatter,
            BooleanSupplier visibleWhen,
            Consumer<T> onChange
    ) {
        super(id, modId, category, (Class<T>) Object.class, defaultSupplier, true, nameKey, descriptionKey, valueTextFormatter, visibleWhen, onChange);
        this.gsonType = gsonType;
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            this.set(this.getDefault());
            return;
        }
        T parsed = ConfigSerializer.GSON.fromJson(element, this.gsonType);
        this.set(parsed);
    }

    @Override
    public JsonElement toJson() {
        return ConfigSerializer.GSON.toJsonTree(this.value, this.gsonType);
    }
}
