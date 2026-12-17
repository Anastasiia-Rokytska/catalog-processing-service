package com.arokytska.catalog.exception;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FileParsingException extends RuntimeException {
    private String filename;

    public FileParsingException(String filename, String message, Throwable cause) {
        super("Cannot parse file %s: %s".formatted(filename, message), cause);
        this.filename = filename;
    }
}
