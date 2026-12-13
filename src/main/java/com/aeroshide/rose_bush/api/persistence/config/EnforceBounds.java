package com.aeroshide.rose_bush.api.persistence.config;

public enum EnforceBounds {
    FALSE,
    MIN_ONLY,
    MAX_ONLY,
    TRUE;

    public boolean enforceMin() {
        return this == MIN_ONLY || this == TRUE;
    }

    public boolean enforceMax() {
        return this == MAX_ONLY || this == TRUE;
    }
}
