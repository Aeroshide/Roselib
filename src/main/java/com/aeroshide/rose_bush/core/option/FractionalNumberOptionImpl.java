package com.aeroshide.rose_bush.core.option;

import com.aeroshide.rose_bush.api.persistence.config.EnforceBounds;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public final class FractionalNumberOptionImpl<N extends Number> extends AbstractOptionImpl<N> {
    private final double min;
    private final double max;
    private final boolean hasBounds;
    private final EnforceBounds enforceBounds;
    private final double step;
    private final boolean useTextField;

    public FractionalNumberOptionImpl(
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
            double min,
            double max,
            boolean hasBounds,
            EnforceBounds enforceBounds,
            double step,
            boolean useTextField
    ) {
        super(id, modId, category, type, defaultSupplier, hidden, nameKey, descriptionKey, valueTextFormatter, visibleWhen, onChange);
        this.min = min;
        this.max = max;
        this.hasBounds = hasBounds;
        this.enforceBounds = enforceBounds != null ? enforceBounds : EnforceBounds.TRUE;
        this.step = step > 0.0 ? step : 0.0;
        this.useTextField = useTextField || !hasBounds;
    }

    public double getMin() {
        return this.min;
    }

    public double getMax() {
        return this.max;
    }

    public boolean hasBounds() {
        return this.hasBounds;
    }

    public EnforceBounds getEnforceBounds() {
        return this.enforceBounds;
    }

    public double getStep() {
        return this.step;
    }

    public boolean isUseTextField() {
        return this.useTextField;
    }

    @Override
    protected N validate(N candidate) {
        if (candidate == null || Double.isNaN(candidate.doubleValue()) || Double.isInfinite(candidate.doubleValue())) {
            return this.getDefault();
        }
        double v = candidate.doubleValue();
        if (this.step > 0.0) {
            double base = this.hasBounds ? this.min : 0.0;
            v = base + Math.round((v - base) / this.step) * this.step;
            v = BigDecimal.valueOf(v).setScale(6, RoundingMode.HALF_UP).doubleValue();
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
    public N castNumber(double v) {
        if (this.getType() == Float.class) {
            return (N) Float.valueOf((float) v);
        }
        return (N) Double.valueOf(v);
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
            this.set(castNumber(element.getAsDouble()));
        }
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(this.value != null ? this.value : 0.0);
    }
}
