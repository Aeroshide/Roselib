package com.aeroshide.rose_bush.api.persistence.config;

public interface RoseOption<T> {
    String getId();

    String getModId();

    String getCategory();

    Class<T> getType();

    T get();

    void set(T value);

    void setUnsafely(Object value);

    T getDefault();

    boolean isDefault();

    void reset();

    boolean isHidden();

    boolean isVisible();

    String getNameKey();

    String getDescriptionKey();

    String formatValue();
}
