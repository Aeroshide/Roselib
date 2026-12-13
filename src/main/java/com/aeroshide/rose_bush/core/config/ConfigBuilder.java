package com.aeroshide.rose_bush.core.config;

import com.aeroshide.rose_bush.api.*;
import com.aeroshide.rose_bush.api.persistence.config.Config;
import com.aeroshide.rose_bush.api.persistence.config.RoseOption;
import com.aeroshide.rose_bush.api.persistence.config.EnforceBounds;
import com.aeroshide.rose_bush.api.persistence.config.RoseConfigRegistry;
import com.aeroshide.rose_bush.api.persistence.config.dto.RoseConfigMetadata;
import com.aeroshide.rose_bush.api.persistence.config.builders.NumberOptionBuilder;
import com.aeroshide.rose_bush.api.persistence.config.builders.OptionBuilder;
import com.aeroshide.rose_bush.api.persistence.config.builders.RoseConfigBuilder;
import com.aeroshide.rose_bush.api.persistence.config.builders.StringOptionBuilder;
import com.aeroshide.rose_bush.core.option.BooleanOptionImpl;
import com.aeroshide.rose_bush.core.option.EnumOptionImpl;
import com.aeroshide.rose_bush.core.option.FractionalNumberOptionImpl;
import com.aeroshide.rose_bush.core.option.HiddenGsonOptionImpl;
import com.aeroshide.rose_bush.core.option.StringOptionImpl;
import com.aeroshide.rose_bush.core.option.WholeNumberOptionImpl;
import com.google.gson.JsonObject;

import java.lang.reflect.Type;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public final class ConfigBuilder implements RoseConfigBuilder {
    private final String modId;
    private Path configPath;
    private int dataVersion = 0;
    private boolean hasConfigScreen = true;
    private BooleanSupplier screenAvailable;
    private BiConsumer<JsonObject, RoseConfigMetadata> onLoad;
    private Consumer<JsonObject> onSave;
    private Runnable onScreenClose;
    private String currentCategory;
    private final Map<String, RoseOption<?>> options = new LinkedHashMap<String, RoseOption<?>>();
    private final Map<String, BooleanSupplier> categoryVisibility = new LinkedHashMap<String, BooleanSupplier>();

    public ConfigBuilder(String modId) {
        if (modId == null || modId.trim().isEmpty()) {
            throw new IllegalArgumentException("modId cannot be null or empty");
        }
        this.modId = modId;
    }

    @Override
    public RoseConfigBuilder file(Path path) {
        this.configPath = path;
        return this;
    }

    @Override
    public RoseConfigBuilder dataVersion(int version) {
        this.dataVersion = version;
        return this;
    }

    @Override
    public RoseConfigBuilder hasConfigScreen(boolean hasScreen) {
        this.hasConfigScreen = hasScreen;
        return this;
    }

    @Override
    public RoseConfigBuilder screenAvailable(BooleanSupplier supplier) {
        this.screenAvailable = supplier;
        return this;
    }

    @Override
    public RoseConfigBuilder onLoad(BiConsumer<JsonObject, RoseConfigMetadata> callback) {
        this.onLoad = callback;
        return this;
    }

    @Override
    public RoseConfigBuilder onSave(Consumer<JsonObject> callback) {
        this.onSave = callback;
        return this;
    }

    @Override
    public RoseConfigBuilder onScreenClose(Runnable callback) {
        this.onScreenClose = callback;
        return this;
    }

    @Override
    public RoseConfigBuilder category(String id) {
        this.currentCategory = id;
        return this;
    }

    @Override
    public RoseConfigBuilder category(String id, BooleanSupplier visibleWhen) {
        this.currentCategory = id;
        if (id != null && visibleWhen != null) {
            this.categoryVisibility.put(id, visibleWhen);
        }
        return this;
    }

    @Override
    public RoseConfigBuilder endCategory() {
        this.currentCategory = null;
        return this;
    }

    private void addOption(RoseOption<?> option) {
        String id = option.getId();
        if (id == null || id.trim().isEmpty() || id.startsWith(".")) {
            throw new IllegalArgumentException("Invalid option id: " + id);
        }
        if (this.options.containsKey(id)) {
            throw new IllegalStateException("Duplicate option id '" + id + "' in mod " + this.modId);
        }
        this.options.put(id, option);
    }

    @Override
    public OptionBuilder<Boolean> booleanOption(String id, final boolean defaultValue) {
        return this.booleanOption(id, new Supplier<Boolean>() {
            @Override
            public Boolean get() {
                return Boolean.valueOf(defaultValue);
            }
        });
    }

    @Override
    public OptionBuilder<Boolean> booleanOption(final String id, final Supplier<Boolean> defaultSupplier) {
        return new BaseOptionBuilder<Boolean>(id) {
            @Override
            public RoseOption<Boolean> register() {
                RoseOption<Boolean> opt = new BooleanOptionImpl(
                        this.id, modId, this.category, defaultSupplier, this.hidden,
                        this.nameKey, this.descriptionKey, this.valueText, this.visibleWhen, this.onChange
                );
                addOption(opt);
                return opt;
            }
        };
    }

    @Override
    public NumberOptionBuilder<Short> shortOption(String id, final short defaultValue) {
        return this.shortOption(id, new Supplier<Short>() {
            @Override
            public Short get() {
                return Short.valueOf(defaultValue);
            }
        });
    }

    @Override
    public NumberOptionBuilder<Short> shortOption(String id, Supplier<Short> defaultSupplier) {
        return new WholeNumberBuilder<Short>(id, Short.class, defaultSupplier);
    }

    @Override
    public NumberOptionBuilder<Integer> intOption(String id, final int defaultValue) {
        return this.intOption(id, new Supplier<Integer>() {
            @Override
            public Integer get() {
                return Integer.valueOf(defaultValue);
            }
        });
    }

    @Override
    public NumberOptionBuilder<Integer> intOption(String id, Supplier<Integer> defaultSupplier) {
        return new WholeNumberBuilder<Integer>(id, Integer.class, defaultSupplier);
    }

    @Override
    public NumberOptionBuilder<Long> longOption(String id, final long defaultValue) {
        return this.longOption(id, new Supplier<Long>() {
            @Override
            public Long get() {
                return Long.valueOf(defaultValue);
            }
        });
    }

    @Override
    public NumberOptionBuilder<Long> longOption(String id, Supplier<Long> defaultSupplier) {
        return new WholeNumberBuilder<Long>(id, Long.class, defaultSupplier);
    }

    @Override
    public NumberOptionBuilder<Float> floatOption(String id, final float defaultValue) {
        return this.floatOption(id, new Supplier<Float>() {
            @Override
            public Float get() {
                return Float.valueOf(defaultValue);
            }
        });
    }

    @Override
    public NumberOptionBuilder<Float> floatOption(String id, Supplier<Float> defaultSupplier) {
        return new FractionalNumberBuilder<Float>(id, Float.class, defaultSupplier);
    }

    @Override
    public NumberOptionBuilder<Double> doubleOption(String id, final double defaultValue) {
        return this.doubleOption(id, new Supplier<Double>() {
            @Override
            public Double get() {
                return Double.valueOf(defaultValue);
            }
        });
    }

    @Override
    public NumberOptionBuilder<Double> doubleOption(String id, Supplier<Double> defaultSupplier) {
        return new FractionalNumberBuilder<Double>(id, Double.class, defaultSupplier);
    }

    @Override
    public StringOptionBuilder stringOption(String id, final String defaultValue) {
        return this.stringOption(id, new Supplier<String>() {
            @Override
            public String get() {
                return defaultValue;
            }
        });
    }

    @Override
    public StringOptionBuilder stringOption(String id, Supplier<String> defaultSupplier) {
        return new StringBuilderImpl(id, defaultSupplier);
    }

    @Override
    public <E extends Enum<E>> OptionBuilder<E> enumOption(String id, Class<E> enumClass, final E defaultValue) {
        return this.enumOption(id, enumClass, new Supplier<E>() {
            @Override
            public E get() {
                return defaultValue;
            }
        });
    }

    @Override
    public <E extends Enum<E>> OptionBuilder<E> enumOption(final String id, final Class<E> enumClass, final Supplier<E> defaultSupplier) {
        return new BaseOptionBuilder<E>(id) {
            @Override
            public RoseOption<E> register() {
                RoseOption<E> opt = new EnumOptionImpl<E>(
                        this.id, modId, this.category, enumClass, defaultSupplier, this.hidden,
                        this.nameKey, this.descriptionKey, this.valueText, this.visibleWhen, this.onChange
                );
                addOption(opt);
                return opt;
            }
        };
    }

    @Override
    public <T> OptionBuilder<T> hiddenOption(final String id, final Supplier<T> defaultSupplier, final Type gsonType) {
        return new BaseOptionBuilder<T>(id) {
            @Override
            public RoseOption<T> register() {
                RoseOption<T> opt = new HiddenGsonOptionImpl<T>(
                        this.id, modId, this.category, defaultSupplier, gsonType,
                        this.nameKey, this.descriptionKey, this.valueText, this.visibleWhen, this.onChange
                );
                addOption(opt);
                return opt;
            }
        };
    }

    @Override
    public Config buildAndRegister() {
        Path resolved = this.configPath != null
                ? this.configPath
                : ModPlatform.getConfigDir().resolve(this.modId + ".json");
        RoseConfig config = new RoseConfig(
                this.modId,
                resolved,
                this.dataVersion,
                this.hasConfigScreen,
                this.screenAvailable,
                this.onLoad,
                this.onSave,
                this.onScreenClose,
                this.options,
                this.categoryVisibility
        );
        RoseConfigRegistry.registerInternal(config);
        if (ConfigSerializer.load(config)) {
            config.save();
        }
        return config;
    }

    private abstract class BaseOptionBuilder<T> implements OptionBuilder<T> {
        protected final String id;
        protected String category = currentCategory;
        protected String nameKey;
        protected String descriptionKey;
        protected boolean hidden = false;
        protected Function<T, String> valueText;
        protected BooleanSupplier visibleWhen;
        protected Consumer<T> onChange;

        protected BaseOptionBuilder(String id) {
            this.id = id;
        }

        @Override
        public OptionBuilder<T> category(String category) {
            this.category = category;
            return this;
        }

        @Override
        public OptionBuilder<T> nameKey(String key) {
            this.nameKey = key;
            return this;
        }

        @Override
        public OptionBuilder<T> descriptionKey(String key) {
            this.descriptionKey = key;
            return this;
        }

        @Override
        public OptionBuilder<T> hidden() {
            this.hidden = true;
            return this;
        }

        @Override
        public OptionBuilder<T> valueText(Function<T, String> formatter) {
            this.valueText = formatter;
            return this;
        }

        @Override
        public OptionBuilder<T> visibleWhen(BooleanSupplier predicate) {
            this.visibleWhen = predicate;
            return this;
        }

        @Override
        public OptionBuilder<T> onChange(Consumer<T> listener) {
            this.onChange = listener;
            return this;
        }
    }

    private final class WholeNumberBuilder<N extends Number> extends BaseOptionBuilder<N> implements NumberOptionBuilder<N> {
        private final Class<N> type;
        private final Supplier<N> defaultSupplier;
        private long min = 0L;
        private long max = 0L;
        private boolean hasBounds = false;
        private EnforceBounds enforceBounds = EnforceBounds.TRUE;
        private long step = 1L;
        private boolean useTextField = false;

        WholeNumberBuilder(String id, Class<N> type, Supplier<N> defaultSupplier) {
            super(id);
            this.type = type;
            this.defaultSupplier = defaultSupplier;
        }

        @Override
        public NumberOptionBuilder<N> bounds(N min, N max) {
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
        public NumberOptionBuilder<N> enforceBounds(EnforceBounds enforce) {
            this.enforceBounds = enforce;
            return this;
        }

        @Override
        public NumberOptionBuilder<N> step(N step) {
            this.step = step.longValue();
            return this;
        }

        @Override
        public NumberOptionBuilder<N> slider() {
            this.useTextField = false;
            return this;
        }

        @Override
        public NumberOptionBuilder<N> textField() {
            this.useTextField = true;
            return this;
        }

        @Override
        public NumberOptionBuilder<N> category(String category) {
            super.category(category);
            return this;
        }

        @Override
        public NumberOptionBuilder<N> nameKey(String key) {
            super.nameKey(key);
            return this;
        }

        @Override
        public NumberOptionBuilder<N> descriptionKey(String key) {
            super.descriptionKey(key);
            return this;
        }

        @Override
        public NumberOptionBuilder<N> hidden() {
            super.hidden();
            return this;
        }

        @Override
        public NumberOptionBuilder<N> valueText(Function<N, String> formatter) {
            super.valueText(formatter);
            return this;
        }

        @Override
        public NumberOptionBuilder<N> visibleWhen(BooleanSupplier predicate) {
            super.visibleWhen(predicate);
            return this;
        }

        @Override
        public NumberOptionBuilder<N> onChange(Consumer<N> listener) {
            super.onChange(listener);
            return this;
        }

        @Override
        public RoseOption<N> register() {
            RoseOption<N> opt = new WholeNumberOptionImpl<N>(
                    this.id, modId, this.category, this.type, this.defaultSupplier, this.hidden,
                    this.nameKey, this.descriptionKey, this.valueText, this.visibleWhen, this.onChange,
                    this.min, this.max, this.hasBounds, this.enforceBounds, this.step, this.useTextField
            );
            addOption(opt);
            return opt;
        }
    }

    private final class FractionalNumberBuilder<N extends Number> extends BaseOptionBuilder<N> implements NumberOptionBuilder<N> {
        private final Class<N> type;
        private final Supplier<N> defaultSupplier;
        private double min = 0.0;
        private double max = 0.0;
        private boolean hasBounds = false;
        private EnforceBounds enforceBounds = EnforceBounds.TRUE;
        private double step = 0.0;
        private boolean useTextField = false;

        FractionalNumberBuilder(String id, Class<N> type, Supplier<N> defaultSupplier) {
            super(id);
            this.type = type;
            this.defaultSupplier = defaultSupplier;
        }

        @Override
        public NumberOptionBuilder<N> bounds(N min, N max) {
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
        public NumberOptionBuilder<N> enforceBounds(EnforceBounds enforce) {
            this.enforceBounds = enforce;
            return this;
        }

        @Override
        public NumberOptionBuilder<N> step(N step) {
            this.step = step.doubleValue();
            return this;
        }

        @Override
        public NumberOptionBuilder<N> slider() {
            this.useTextField = false;
            return this;
        }

        @Override
        public NumberOptionBuilder<N> textField() {
            this.useTextField = true;
            return this;
        }

        @Override
        public NumberOptionBuilder<N> category(String category) {
            super.category(category);
            return this;
        }

        @Override
        public NumberOptionBuilder<N> nameKey(String key) {
            super.nameKey(key);
            return this;
        }

        @Override
        public NumberOptionBuilder<N> descriptionKey(String key) {
            super.descriptionKey(key);
            return this;
        }

        @Override
        public NumberOptionBuilder<N> hidden() {
            super.hidden();
            return this;
        }

        @Override
        public NumberOptionBuilder<N> valueText(Function<N, String> formatter) {
            super.valueText(formatter);
            return this;
        }

        @Override
        public NumberOptionBuilder<N> visibleWhen(BooleanSupplier predicate) {
            super.visibleWhen(predicate);
            return this;
        }

        @Override
        public NumberOptionBuilder<N> onChange(Consumer<N> listener) {
            super.onChange(listener);
            return this;
        }

        @Override
        public RoseOption<N> register() {
            RoseOption<N> opt = new FractionalNumberOptionImpl<N>(
                    this.id, modId, this.category, this.type, this.defaultSupplier, this.hidden,
                    this.nameKey, this.descriptionKey, this.valueText, this.visibleWhen, this.onChange,
                    this.min, this.max, this.hasBounds, this.enforceBounds, this.step, this.useTextField
            );
            addOption(opt);
            return opt;
        }
    }

    private final class StringBuilderImpl extends BaseOptionBuilder<String> implements StringOptionBuilder {
        private final Supplier<String> defaultSupplier;
        private int maxChars = 256;

        StringBuilderImpl(String id, Supplier<String> defaultSupplier) {
            super(id);
            this.defaultSupplier = defaultSupplier;
        }

        @Override
        public StringOptionBuilder maxChars(int maxChars) {
            this.maxChars = maxChars;
            return this;
        }

        @Override
        public StringOptionBuilder category(String category) {
            super.category(category);
            return this;
        }

        @Override
        public StringOptionBuilder nameKey(String key) {
            super.nameKey(key);
            return this;
        }

        @Override
        public StringOptionBuilder descriptionKey(String key) {
            super.descriptionKey(key);
            return this;
        }

        @Override
        public StringOptionBuilder hidden() {
            super.hidden();
            return this;
        }

        @Override
        public StringOptionBuilder valueText(Function<String, String> formatter) {
            super.valueText(formatter);
            return this;
        }

        @Override
        public StringOptionBuilder visibleWhen(BooleanSupplier predicate) {
            super.visibleWhen(predicate);
            return this;
        }

        @Override
        public StringOptionBuilder onChange(Consumer<String> listener) {
            super.onChange(listener);
            return this;
        }

        @Override
        public RoseOption<String> register() {
            RoseOption<String> opt = new StringOptionImpl(
                    this.id, modId, this.category, this.defaultSupplier, this.hidden,
                    this.nameKey, this.descriptionKey, this.valueText, this.visibleWhen, this.onChange,
                    this.maxChars
            );
            addOption(opt);
            return opt;
        }
    }
}
