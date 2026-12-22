package com.arokytska.catalog.exception;

public class CsvParsingException extends FileParsingException {
    public CsvParsingException(String filename, Throwable cause) {
        super(filename, cause.getMessage(), cause);
    }
}
