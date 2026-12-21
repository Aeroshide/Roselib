package com.aeroshide.rose_bush.core.world;

import com.aeroshide.rose_bush.api.persistence.config.EnforceBounds;
import com.aeroshide.rose_bush.api.persistence.world.WorldOption;
import com.aeroshide.rose_bush.core.config.ConfigSerializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import net.minecraft.server.MinecraftServer;

import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

public abstract class WorldOptionSpec<T> implements WorldOption<T> {
    private final String id;
    private final String modId;
    private final Class<T> type;
    private final Supplier<T> defaultSupplier;
    private final BiConsumer<MinecraftServer, T> onChange;
    private WorldConfigImpl owner;

    protected WorldOptionSpec(
            String id,
            String modId,
            Class<T> type,
            Supplier<T> defaultSupplier,
            BiConsumer<MinecraftServer, T> onChange
    ) {
        this.id = id;
        this.modId = modId;
        this.type = type;
        this.defaultSupplier = defaultSupplier;
        this.onChange = onChange;
    }

    void bindOwner(WorldConfigImpl owner) {
        this.owner = owner;
    }

    private WorldConfigImpl requireOwner() {
        if (this.owner == null) {
            throw new IllegalStateException("WorldOption '" + this.id + "' is not bound to a built WorldConfig");
        }
        return this.owner;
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
    public Class<T> getType() {
        return this.type;
    }

    @Override
    public T get(MinecraftServer server) {
        return requireOwner().getValue(server, this);
    }

    @Override
    public void set(MinecraftServer server, T value) {
        requireOwner().setValue(server, this, value);
    }

    @SuppressWarnings("unchecked")
    @Override
    public void setUnsafely(MinecraftServer server, Object value) {
        this.set(server, (T) value);
    }

    @Override
    public T getDefault() {
        return this.defaultSupplier.get();
    }

    @Override
    public boolean isDefault(MinecraftServer server) {
        return Objects.equals(this.get(server), this.getDefault());
    }

    @Override
    public void reset(MinecraftServer server) {
        this.set(server, this.getDefault());
    }

    void fireOnChange(MinecraftServer server, T newValue) {
        if (this.onChange != null) {
            this.onChange.accept(server, newValue);
        }
    }

    public T validate(T candidate) {
        return candidate;
    }

    public abstract T fromJson(JsonElement element);

    public abstract JsonElement toJson(T value);

    public static final class BooleanSpec extends WorldOptionSpec<Boolean> {
        public BooleanSpec(String id, String modId, Supplier<Boolean> defaultSupplier, BiConsumer<MinecraftServer, Boolean> onChange) {
            super(id, modId, Boolean.class, defaultSupplier, onChange);
        }

        @Override
        public Boolean validate(Boolean candidate) {
            return candidate != null ? candidate : this.getDefault();
        }

        @Override
        public Boolean fromJson(JsonElement element) {
            if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isBoolean()) {
                return Boolean.valueOf(element.getAsBoolean());
            }
            return null;
        }

        @Override
        public JsonElement toJson(Boolean value) {
            return new JsonPrimitive(Boolean.TRUE.equals(value));
        }
    }

    public static final class WholeNumberSpec<N extends Number> extends WorldOptionSpec<N> {
        private final long min;
        private final long max;
        private final boolean hasBounds;
        private final EnforceBounds enforceBounds;
        private final long step;

        public WholeNumberSpec(
                String id,
                String modId,
                Class<N> type,
                Supplier<N> defaultSupplier,
                BiConsumer<MinecraftServer, N> onChange,
                long min,
                long max,
                boolean hasBounds,
                EnforceBounds enforceBounds,
                long step
        ) {
            super(id, modId, type, defaultSupplier, onChange);
            this.min = min;
            this.max = max;
            this.hasBounds = hasBounds;
            this.enforceBounds = enforceBounds != null ? enforceBounds : EnforceBounds.TRUE;
            this.step = step > 0L ? step : 1L;
        }

        @Override
        public N validate(N candidate) {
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
        private N castNumber(long v) {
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
        public N fromJson(JsonElement element) {
            if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
                return castNumber(element.getAsLong());
            }
            return null;
        }

        @Override
        public JsonElement toJson(N value) {
            return new JsonPrimitive(value != null ? value : 0);
        }
    }

    public static final class FractionalNumberSpec<N extends Number> extends WorldOptionSpec<N> {
        private final double min;
        private final double max;
        private final boolean hasBounds;
        private final EnforceBounds enforceBounds;
        private final double step;

        public FractionalNumberSpec(
                String id,
                String modId,
                Class<N> type,
                Supplier<N> defaultSupplier,
                BiConsumer<MinecraftServer, N> onChange,
                double min,
                double max,
                boolean hasBounds,
                EnforceBounds enforceBounds,
                double step
        ) {
            super(id, modId, type, defaultSupplier, onChange);
            this.min = min;
            this.max = max;
            this.hasBounds = hasBounds;
            this.enforceBounds = enforceBounds != null ? enforceBounds : EnforceBounds.TRUE;
            this.step = step > 0.0 ? step : 0.0;
        }

        @Override
        public N validate(N candidate) {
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
        private N castNumber(double v) {
            if (this.getType() == Float.class) {
                return (N) Float.valueOf((float) v);
            }
            return (N) Double.valueOf(v);
        }

        @Override
        public N fromJson(JsonElement element) {
            if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
                return castNumber(element.getAsDouble());
            }
            return null;
        }

        @Override
        public JsonElement toJson(N value) {
            return new JsonPrimitive(value != null ? value : 0.0);
        }
    }

    public static final class StringSpec extends WorldOptionSpec<String> {
        private final int maxChars;

        public StringSpec(String id, String modId, Supplier<String> defaultSupplier, BiConsumer<MinecraftServer, String> onChange, int maxChars) {
            super(id, modId, String.class, defaultSupplier, onChange);
            this.maxChars = maxChars > 0 ? maxChars : 256;
        }

        @Override
        public String validate(String candidate) {
            if (candidate == null) {
                return "";
            }
            if (candidate.length() > this.maxChars) {
                return candidate.substring(0, this.maxChars);
            }
            return candidate;
        }

        @Override
        public String fromJson(JsonElement element) {
            if (element != null && element.isJsonPrimitive()) {
                return element.getAsString();
            }
            return null;
        }

        @Override
        public JsonElement toJson(String value) {
            return new JsonPrimitive(value != null ? value : "");
        }
    }

    public static final class EnumSpec<E extends Enum<E>> extends WorldOptionSpec<E> {
        private final E[] constants;

        public EnumSpec(String id, String modId, Class<E> enumClass, Supplier<E> defaultSupplier, BiConsumer<MinecraftServer, E> onChange) {
            super(id, modId, enumClass, defaultSupplier, onChange);
            this.constants = enumClass.getEnumConstants();
        }

        @Override
        public E validate(E candidate) {
            return candidate != null ? candidate : this.getDefault();
        }

        @Override
        public E fromJson(JsonElement element) {
            if (element == null || !element.isJsonPrimitive() || this.constants == null) {
                return null;
            }
            String raw = element.getAsString();
            for (E constant : this.constants) {
                if (constant.name().equalsIgnoreCase(raw)) {
                    return constant;
                }
            }
            return null;
        }

        @Override
        public JsonElement toJson(E value) {
            return new JsonPrimitive(value != null ? value.name() : "");
        }
    }

    public static final class HiddenGsonSpec<T> extends WorldOptionSpec<T> {
        private final Type gsonType;

        @SuppressWarnings("unchecked")
        public HiddenGsonSpec(String id, String modId, Supplier<T> defaultSupplier, Type gsonType, BiConsumer<MinecraftServer, T> onChange) {
            super(id, modId, (Class<T>) Object.class, defaultSupplier, onChange);
            this.gsonType = gsonType;
        }

        @Override
        public T fromJson(JsonElement element) {
            if (element == null || element.isJsonNull()) {
                return this.getDefault();
            }
            return ConfigSerializer.GSON.fromJson(element, this.gsonType);
        }

        @Override
        public JsonElement toJson(T value) {
            return ConfigSerializer.GSON.toJsonTree(value, this.gsonType);
        }
    }
}
