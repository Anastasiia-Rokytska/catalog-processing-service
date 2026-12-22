package com.arokytska.catalog.parser;

public enum FileFormat {
    CSV("csv"),
    JSON("json");
    private final String extension;

    FileFormat(String extension) {
        this.extension = extension;
    }

    String extension() {
        return extension;
    }

    boolean matches(String extension) {
        return this.extension.equalsIgnoreCase(extension);
    }
}
