package com.aeroshide.rose_bush.api.networking.updater;

@FunctionalInterface
public interface UpdateProvider {
    UpdateResult check(UpdateContext context) throws Exception;
}
