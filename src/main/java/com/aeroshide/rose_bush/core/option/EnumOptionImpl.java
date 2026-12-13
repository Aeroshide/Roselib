package com.aeroshide.rose_bush.core.option;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public final class EnumOptionImpl<E extends Enum<E>> extends AbstractOptionImpl<E> {
    private final E[] constants;

    public EnumOptionImpl(
            String id,
            String modId,
            String category,
            Class<E> enumClass,
            Supplier<E> defaultSupplier,
            boolean hidden,
            String nameKey,
            String descriptionKey,
            Function<E, String> valueTextFormatter,
            BooleanSupplier visibleWhen,
            Consumer<E> onChange
    ) {
        super(id, modId, category, enumClass, defaultSupplier, hidden, nameKey, descriptionKey, valueTextFormatter, visibleWhen, onChange);
        this.constants = enumClass.getEnumConstants();
    }

    public E[] getConstants() {
        return this.constants;
    }

    public void cycle(int delta) {
        if (this.constants == null || this.constants.length == 0) {
            return;
        }
        int idx = this.value != null ? this.value.ordinal() : 0;
        int next = (idx + delta) % this.constants.length;
        if (next < 0) {
            next += this.constants.length;
        }
        this.set(this.constants[next]);
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element == null || !element.isJsonPrimitive()) {
            return;
        }
        String raw = element.getAsString();
        if (this.constants == null) {
            return;
        }
        for (E constant : this.constants) {
            if (constant.name().equalsIgnoreCase(raw)) {
                this.set(constant);
                return;
            }
        }
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(this.value != null ? this.value.name() : "");
    }
}
