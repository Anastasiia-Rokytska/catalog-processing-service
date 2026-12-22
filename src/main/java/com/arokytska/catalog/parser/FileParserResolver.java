package com.arokytska.catalog.parser;

import com.arokytska.catalog.exception.UnsupportedFileFormatException;
import lombok.extern.slf4j.Slf4j;

import java.nio.file.Path;
import java.util.List;


@Slf4j
public class FileParserResolver {
    private final List<FileParser> parsers;

    public FileParserResolver(List<FileParser> parsers) {
        this.parsers = parsers;
        log.info("Available file parsers: {}",
                parsers.stream().map(p -> p.getClass().getSimpleName()).toList());
    }

    public FileParser getParser(String extension) {
        return parsers
                .stream()
                .filter(p -> p.supports(extension))
                .findFirst()
                .orElseThrow(() -> new UnsupportedFileFormatException(extension));
    }

    public FileParser getParser(Path path) {
        return getParser(extensionOf(path));
    }

    public String extensionOf(Path path) {
        String filename = path.getFileName().toString();
        int dotIndex = filename.lastIndexOf('.');

        return dotIndex < 0 ? "" : filename.substring(dotIndex + 1);
    }
}
