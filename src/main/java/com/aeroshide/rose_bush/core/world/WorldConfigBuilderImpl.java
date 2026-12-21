package com.aeroshide.rose_bush.core.world;

import com.aeroshide.rose_bush.api.persistence.config.EnforceBounds;
import com.aeroshide.rose_bush.api.persistence.config.dto.RoseConfigMetadata;
import com.aeroshide.rose_bush.api.persistence.world.WorldConfig;
import com.aeroshide.rose_bush.api.persistence.world.WorldConfigRegistry;
import com.aeroshide.rose_bush.api.persistence.world.WorldOption;
import com.aeroshide.rose_bush.api.persistence.world.builders.WorldConfigBuilder;
import com.aeroshide.rose_bush.api.persistence.world.builders.WorldNumberOptionBuilder;
import com.aeroshide.rose_bush.api.persistence.world.builders.WorldOptionBuilder;
import com.aeroshide.rose_bush.api.persistence.world.builders.WorldStringOptionBuilder;
import com.google.gson.JsonObject;
import net.minecraft.server.MinecraftServer;

import java.lang.reflect.Type;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class WorldConfigBuilderImpl implements WorldConfigBuilder {
    private final String modId;
    private String relativePath;
    private int dataVersion = 0;
    private BiConsumer<JsonObject, RoseConfigMetadata> onLoad;
    private Consumer<JsonObject> onSave;
    private final Map<String, WorldOptionSpec<?>> specs = new LinkedHashMap<String, WorldOptionSpec<?>>();

    public WorldConfigBuilderImpl(String modId) {
        if (modId == null || modId.trim().isEmpty()) {
            throw new IllegalArgumentException("modId cannot be null or empty");
        }
        this.modId = modId;
    }

    @Override
    public WorldConfigBuilder file(String relativePath) {
        WorldPathResolver.validateRelativePath(relativePath);
        this.relativePath = relativePath;
        return this;
    }

    @Override
    public WorldConfigBuilder dataVersion(int version) {
        this.dataVersion = version;
        return this;
    }

    @Override
    public WorldConfigBuilder onLoad(BiConsumer<JsonObject, RoseConfigMetadata> callback) {
        this.onLoad = callback;
        return this;
    }

    @Override
    public WorldConfigBuilder onSave(Consumer<JsonObject> callback) {
        this.onSave = callback;
        return this;
    }

    private void addSpec(WorldOptionSpec<?> spec) {
        String id = spec.getId();
        if (id == null || id.trim().isEmpty() || id.startsWith(".")) {
            throw new IllegalArgumentException("Invalid world option id: " + id);
        }
        if (this.specs.containsKey(id)) {
            throw new IllegalStateException("Duplicate world option id '" + id + "' in mod " + this.modId);
        }
        this.specs.put(id, spec);
    }

    @Override
    public WorldOptionBuilder<Boolean> booleanOption(String id, final boolean defaultValue) {
        return this.booleanOption(id, new Supplier<Boolean>() {
            @Override
            public Boolean get() {
                return Boolean.valueOf(defaultValue);
            }
        });
    }

    @Override
    public WorldOptionBuilder<Boolean> booleanOption(final String id, final Supplier<Boolean> defaultSupplier) {
        return new BaseOptionBuilder<Boolean>(id) {
            @Override
            public WorldOption<Boolean> register() {
                WorldOptionSpec<Boolean> spec = new WorldOptionSpec.BooleanSpec(this.id, modId, defaultSupplier, this.onChange);
                addSpec(spec);
                return spec;
            }
        };
    }

    @Override
    public WorldNumberOptionBuilder<Short> shortOption(String id, final short defaultValue) {
        return this.shortOption(id, new Supplier<Short>() {
            @Override
            public Short get() {
                return Short.valueOf(defaultValue);
            }
        });
    }

    @Override
    public WorldNumberOptionBuilder<Short> shortOption(String id, Supplier<Short> defaultSupplier) {
        return new WholeNumberBuilder<Short>(id, Short.class, defaultSupplier);
    }

    @Override
    public WorldNumberOptionBuilder<Integer> intOption(String id, final int defaultValue) {
        return this.intOption(id, new Supplier<Integer>() {
            @Override
            public Integer get() {
                return Integer.valueOf(defaultValue);
            }
        });
    }

    @Override
    public WorldNumberOptionBuilder<Integer> intOption(String id, Supplier<Integer> defaultSupplier) {
        return new WholeNumberBuilder<Integer>(id, Integer.class, defaultSupplier);
    }

    @Override
    public WorldNumberOptionBuilder<Long> longOption(String id, final long defaultValue) {
        return this.longOption(id, new Supplier<Long>() {
            @Override
            public Long get() {
                return Long.valueOf(defaultValue);
            }
        });
    }

    @Override
    public WorldNumberOptionBuilder<Long> longOption(String id, Supplier<Long> defaultSupplier) {
        return new WholeNumberBuilder<Long>(id, Long.class, defaultSupplier);
    }

    @Override
    public WorldNumberOptionBuilder<Float> floatOption(String id, final float defaultValue) {
        return this.floatOption(id, new Supplier<Float>() {
            @Override
            public Float get() {
                return Float.valueOf(defaultValue);
            }
        });
    }

    @Override
    public WorldNumberOptionBuilder<Float> floatOption(String id, Supplier<Float> defaultSupplier) {
        return new FractionalNumberBuilder<Float>(id, Float.class, defaultSupplier);
    }

    @Override
    public WorldNumberOptionBuilder<Double> doubleOption(String id, final double defaultValue) {
        return this.doubleOption(id, new Supplier<Double>() {
            @Override
            public Double get() {
                return Double.valueOf(defaultValue);
            }
        });
    }

    @Override
    public WorldNumberOptionBuilder<Double> doubleOption(String id, Supplier<Double> defaultSupplier) {
        return new FractionalNumberBuilder<Double>(id, Double.class, defaultSupplier);
    }

    @Override
    public WorldStringOptionBuilder stringOption(String id, final String defaultValue) {
        return this.stringOption(id, new Supplier<String>() {
            @Override
            public String get() {
                return defaultValue;
            }
        });
    }

    @Override
    public WorldStringOptionBuilder stringOption(String id, Supplier<String> defaultSupplier) {
        return new StringBuilderImpl(id, defaultSupplier);
    }

    @Override
    public <E extends Enum<E>> WorldOptionBuilder<E> enumOption(String id, Class<E> enumClass, final E defaultValue) {
        return this.enumOption(id, enumClass, new Supplier<E>() {
            @Override
            public E get() {
                return defaultValue;
            }
        });
    }

    @Override
    public <E extends Enum<E>> WorldOptionBuilder<E> enumOption(final String id, final Class<E> enumClass, final Supplier<E> defaultSupplier) {
        return new BaseOptionBuilder<E>(id) {
            @Override
            public WorldOption<E> register() {
                WorldOptionSpec<E> spec = new WorldOptionSpec.EnumSpec<E>(this.id, modId, enumClass, defaultSupplier, this.onChange);
                addSpec(spec);
                return spec;
            }
        };
    }

    @Override
    public <T> WorldOptionBuilder<T> hiddenOption(final String id, final Supplier<T> defaultSupplier, final Type gsonType) {
        return new BaseOptionBuilder<T>(id) {
            @Override
            public WorldOption<T> register() {
                WorldOptionSpec<T> spec = new WorldOptionSpec.HiddenGsonSpec<T>(this.id, modId, defaultSupplier, gsonType, this.onChange);
                addSpec(spec);
                return spec;
            }
        };
    }

    @Override
    public WorldConfig buildAndRegister() {
        String resolvedPath = this.relativePath != null ? this.relativePath : (this.modId + ".json");
        WorldPathResolver.validateRelativePath(resolvedPath);
        WorldConfigImpl config = new WorldConfigImpl(
                this.modId,
                resolvedPath,
                this.dataVersion,
                this.onLoad,
                this.onSave,
                this.specs
        );
        WorldConfigRegistry.registerInternal(config);
        return config;
    }

    private abstract class BaseOptionBuilder<T> implements WorldOptionBuilder<T> {
        protected final String id;
        protected BiConsumer<MinecraftServer, T> onChange;

        protected BaseOptionBuilder(String id) {
            this.id = id;
        }

        @Override
        public WorldOptionBuilder<T> onChange(BiConsumer<MinecraftServer, T> listener) {
            this.onChange = listener;
            return this;
        }
    }

    private final class WholeNumberBuilder<N extends Number> extends BaseOptionBuilder<N> implements WorldNumberOptionBuilder<N> {
        private final Class<N> type;
        private final Supplier<N> defaultSupplier;
        private long min = 0L;
        private long max = 0L;
        private boolean hasBounds = false;
        private EnforceBounds enforceBounds = EnforceBounds.TRUE;
        private long step = 1L;

        WholeNumberBuilder(String id, Class<N> type, Supplier<N> defaultSupplier) {
            super(id);
            this.type = type;
            this.defaultSupplier = defaultSupplier;
        }

        @Override
        public WorldNumberOptionBuilder<N> bounds(N min, N max) {
            long minVal = min.longValue();
            long maxVal = max.longValue();
            if (minVal > maxVal) {
                throw new IllegalArgumentException("min (" + minVal + ") cannot be greater than max (" + maxVal + ")");
            }
            this.min = minVal;
            this.max = maxVal;
            this.hasBounds = true;
            return this;
        }

        @Override
        public WorldNumberOptionBuilder<N> enforceBounds(EnforceBounds enforce) {
            this.enforceBounds = enforce;
            return this;
        }

        @Override
        public WorldNumberOptionBuilder<N> step(N step) {
            this.step = step.longValue();
            return this;
        }

        @Override
        public WorldNumberOptionBuilder<N> onChange(BiConsumer<MinecraftServer, N> listener) {
            super.onChange(listener);
            return this;
        }

        @Override
        public WorldOption<N> register() {
            WorldOptionSpec<N> spec = new WorldOptionSpec.WholeNumberSpec<N>(
                    this.id, modId, this.type, this.defaultSupplier, this.onChange,
                    this.min, this.max, this.hasBounds, this.enforceBounds, this.step
            );
            addSpec(spec);
            return spec;
        }
    }

    private final class FractionalNumberBuilder<N extends Number> extends BaseOptionBuilder<N> implements WorldNumberOptionBuilder<N> {
        private final Class<N> type;
        private final Supplier<N> defaultSupplier;
        private double min = 0.0;
        private double max = 0.0;
        private boolean hasBounds = false;
        private EnforceBounds enforceBounds = EnforceBounds.TRUE;
        private double step = 0.0;

        FractionalNumberBuilder(String id, Class<N> type, Supplier<N> defaultSupplier) {
            super(id);
            this.type = type;
            this.defaultSupplier = defaultSupplier;
        }

        @Override
        public WorldNumberOptionBuilder<N> bounds(N min, N max) {
            double minVal = min.doubleValue();
            double maxVal = max.doubleValue();
            if (minVal > maxVal) {
                throw new IllegalArgumentException("min (" + minVal + ") cannot be greater than max (" + maxVal + ")");
            }
            this.min = minVal;
            this.max = maxVal;
            this.hasBounds = true;
            return this;
        }

        @Override
        public WorldNumberOptionBuilder<N> enforceBounds(EnforceBounds enforce) {
            this.enforceBounds = enforce;
            return this;
        }

        @Override
        public WorldNumberOptionBuilder<N> step(N step) {
            this.step = step.doubleValue();
            return this;
        }

        @Override
        public WorldNumberOptionBuilder<N> onChange(BiConsumer<MinecraftServer, N> listener) {
            super.onChange(listener);
            return this;
        }

        @Override
        public WorldOption<N> register() {
            WorldOptionSpec<N> spec = new WorldOptionSpec.FractionalNumberSpec<N>(
                    this.id, modId, this.type, this.defaultSupplier, this.onChange,
                    this.min, this.max, this.hasBounds, this.enforceBounds, this.step
            );
            addSpec(spec);
            return spec;
        }
    }

    private final class StringBuilderImpl extends BaseOptionBuilder<String> implements WorldStringOptionBuilder {
        private final Supplier<String> defaultSupplier;
        private int maxChars = 256;

        StringBuilderImpl(String id, Supplier<String> defaultSupplier) {
            super(id);
            this.defaultSupplier = defaultSupplier;
        }

        @Override
        public WorldStringOptionBuilder maxChars(int maxChars) {
            this.maxChars = maxChars;
            return this;
        }

        @Override
        public WorldStringOptionBuilder onChange(BiConsumer<MinecraftServer, String> listener) {
            super.onChange(listener);
            return this;
        }

        @Override
        public WorldOption<String> register() {
            WorldOptionSpec<String> spec = new WorldOptionSpec.StringSpec(
                    this.id, modId, this.defaultSupplier, this.onChange, this.maxChars
            );
            addSpec(spec);
            return spec;
        }
    }
}
