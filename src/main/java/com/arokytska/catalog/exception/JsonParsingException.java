package com.arokytska.catalog.exception;

public class JsonParsingException extends FileParsingException {

    public JsonParsingException(String filename, Throwable cause) {
        super(filename, cause.getMessage(), cause);
    }
}
