package com.aeroshide.rose_bush.core.option;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public final class StringOptionImpl extends AbstractOptionImpl<String> {
    private final int maxChars;

    public StringOptionImpl(
            String id,
            String modId,
            String category,
            Supplier<String> defaultSupplier,
            boolean hidden,
            String nameKey,
            String descriptionKey,
            Function<String, String> valueTextFormatter,
            BooleanSupplier visibleWhen,
            Consumer<String> onChange,
            int maxChars
    ) {
        super(id, modId, category, String.class, defaultSupplier, hidden, nameKey, descriptionKey, valueTextFormatter, visibleWhen, onChange);
        this.maxChars = maxChars > 0 ? maxChars : 256;
    }

    public int getMaxChars() {
        return this.maxChars;
    }

    @Override
    protected String validate(String candidate) {
        if (candidate == null) {
            return "";
        }
        if (candidate.length() > this.maxChars) {
            return candidate.substring(0, this.maxChars);
        }
        return candidate;
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element != null && element.isJsonPrimitive()) {
            this.set(element.getAsString());
        }
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(this.value != null ? this.value : "");
    }
}
