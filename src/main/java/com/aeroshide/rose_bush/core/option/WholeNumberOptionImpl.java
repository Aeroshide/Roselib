package com.aeroshide.rose_bush.core.option;

import com.aeroshide.rose_bush.api.persistence.config.EnforceBounds;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public final class WholeNumberOptionImpl<N extends Number> extends AbstractOptionImpl<N> {
    private final long min;
    private final long max;
    private final boolean hasBounds;
    private final EnforceBounds enforceBounds;
    private final long step;
    private final boolean useTextField;

    public WholeNumberOptionImpl(
            String id,
            String modId,
            String category,
            Class<N> type,
            Supplier<N> defaultSupplier,
            boolean hidden,
            String nameKey,
            String descriptionKey,
            Function<N, String> valueTextFormatter,
            BooleanSupplier visibleWhen,
            Consumer<N> onChange,
            long min,
            long max,
            boolean hasBounds,
            EnforceBounds enforceBounds,
            long step,
            boolean useTextField
    ) {
        super(id, modId, category, type, defaultSupplier, hidden, nameKey, descriptionKey, valueTextFormatter, visibleWhen, onChange);
        this.min = min;
        this.max = max;
        this.hasBounds = hasBounds;
        this.enforceBounds = enforceBounds != null ? enforceBounds : EnforceBounds.TRUE;
        this.step = step > 0L ? step : 1L;
        this.useTextField = useTextField || !hasBounds;
    }

    public long getMin() {
        return this.min;
    }

    public long getMax() {
        return this.max;
    }

    public boolean hasBounds() {
        return this.hasBounds;
    }

    public EnforceBounds getEnforceBounds() {
        return this.enforceBounds;
    }

    public long getStep() {
        return this.step;
    }

    public boolean isUseTextField() {
        return this.useTextField;
    }

    @Override
    protected N validate(N candidate) {
        if (candidate == null) {
            return this.getDefault();
        }
        long v = candidate.longValue();
        if (this.step > 1L) {
            long base = this.hasBounds ? this.min : 0L;
            v = base + Math.round((double) (v - base) / (double) this.step) * this.step;
        }
        if (this.hasBounds) {
            if (this.enforceBounds.enforceMin() && v < this.min) {
                v = this.min;
            }
            if (this.enforceBounds.enforceMax() && v > this.max) {
                v = this.max;
            }
        }
        return castNumber(v);
    }

    @SuppressWarnings("unchecked")
    public N castNumber(long v) {
        Class<N> t = this.getType();
        if (t == Short.class) {
            return (N) Short.valueOf((short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, v)));
        }
        if (t == Integer.class) {
            return (N) Integer.valueOf((int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, v)));
        }
        return (N) Long.valueOf(v);
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
            this.set(castNumber(element.getAsLong()));
        }
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(this.value != null ? this.value : 0);
    }
}
