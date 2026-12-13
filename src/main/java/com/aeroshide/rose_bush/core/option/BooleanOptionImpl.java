package com.aeroshide.rose_bush.core.option;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public final class BooleanOptionImpl extends AbstractOptionImpl<Boolean> {
    public BooleanOptionImpl(
            String id,
            String modId,
            String category,
            Supplier<Boolean> defaultSupplier,
            boolean hidden,
            String nameKey,
            String descriptionKey,
            Function<Boolean, String> valueTextFormatter,
            BooleanSupplier visibleWhen,
            Consumer<Boolean> onChange
    ) {
        super(id, modId, category, Boolean.class, defaultSupplier, hidden, nameKey, descriptionKey, valueTextFormatter, visibleWhen, onChange);
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isBoolean()) {
            this.set(element.getAsBoolean());
        }
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(Boolean.TRUE.equals(this.value));
    }
}
