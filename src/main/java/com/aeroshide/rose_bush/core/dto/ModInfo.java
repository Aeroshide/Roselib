package com.aeroshide.rose_bush.core.dto;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public final class ModInfo {
    public static final class Author {
        private final String name;
        private final String homepage;

        public Author(String name, String homepage) {
            this.name = name;
            this.homepage = homepage;
        }

        public String getName() {
            return this.name;
        }

        public String getHomepage() {
            return this.homepage;
        }
    }

    @FunctionalInterface
    public interface IconOpener {
        Optional<InputStream> open(int size) throws IOException;
    }

    private final String modId;
    private final String name;
    private final String version;
    private final String description;
    private final List<Author> authors;
    private final IconOpener iconOpener;

    public ModInfo(String modId, String name, String version, String description, List<Author> authors, IconOpener iconOpener) {
        this.modId = modId;
        this.name = name;
        this.version = version;
        this.description = description != null ? description : "";
        this.authors = authors != null ? Collections.unmodifiableList(authors) : Collections.<Author>emptyList();
        this.iconOpener = iconOpener;
    }

    public String getModId() {
        return this.modId;
    }

    public String getName() {
        return this.name;
    }

    public String getVersion() {
        return this.version;
    }

    public String getDescription() {
        return this.description;
    }

    public List<Author> getAuthors() {
        return this.authors;
    }

    public Optional<InputStream> openIcon(int size) throws IOException {
        return this.iconOpener != null ? this.iconOpener.open(size) : Optional.<InputStream>empty();
    }
}
