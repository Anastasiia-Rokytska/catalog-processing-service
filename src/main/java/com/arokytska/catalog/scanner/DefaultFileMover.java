package com.arokytska.catalog.scanner;

import com.arokytska.catalog.config.FileProcessingProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;

@Slf4j
@Component
public class DefaultFileMover implements FileMover{

    static final String ERROR_FILE_SUFFIX = ".error";

    private final Path processedDir;
    private final Path failedDir;

    public DefaultFileMover(FileProcessingProperties properties) {
        this.processedDir = Path.of(properties.getProcessedDir());
        this.failedDir = Path.of(properties.getFailedDir());
    }

    @Override
    public Path moveToProcessed(Path file) throws IOException {
        Path target = moveTo(processedDir, file);
        log.info("Moved {} to {}", file.getFileName(), processedDir);
        return target;
    }

    @Override
    public Path moveToFailed(Path file, String errorMessage) throws IOException {
        Path target = moveTo(failedDir, file);
        Path errorFile = target.resolveSibling(target.getFileName() + ERROR_FILE_SUFFIX);
        Files.writeString(errorFile, errorMessage);
        log.warn("Moved {} to {}: {}", file.getFileName(), failedDir, errorMessage);

        return target;
    }

    private Path moveTo(Path directory, Path file) throws IOException {
        Path target = directory.resolve(file.getFileName());
        return Files.move(file, target, REPLACE_EXISTING);
    }
}
