package com.arokytska.catalog.scaner;

import com.arokytska.catalog.config.FileProcessingProperties;
import com.arokytska.catalog.scanner.DefaultFileMover;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

public class DefaultFileMoverTest {

    @TempDir
    Path tempDir;

    private Path inputDir;
    private Path processedDir;
    private Path failedDir;
    private DefaultFileMover mover;

    @BeforeEach
    void setUp() throws IOException {
        inputDir = Files.createDirectory(tempDir.resolve("input"));
        processedDir = Files.createDirectory(tempDir.resolve("processed"));
        failedDir = Files.createDirectory(tempDir.resolve("failed"));

        FileProcessingProperties properties = new FileProcessingProperties();
        properties.setInputDir(inputDir.toString());
        properties.setProcessedDir(processedDir.toString());
        properties.setFailedDir(failedDir.toString());
        mover = new DefaultFileMover(properties);

    }

    @Test
    void shouldMoveFileToProcessed() throws IOException {
        Path file = Files.writeString(inputDir.resolve("products.json"),"{}");
        Path moved = mover.moveToProcessed(file);

        assertThat(moved).isEqualTo(processedDir.resolve("products.json")).hasContent("{}");
        assertThat(file).doesNotExist();
    }

    @Test
    void shouldReplaceProcessedFileThatAlreadyExist() throws IOException {
        Files.writeString(processedDir.resolve("products.json"),"old");
        Path file = Files.writeString(inputDir.resolve("products.json"),"new");
        Path moved = mover.moveToProcessed(file);

        assertThat(moved).hasContent("new");
        assertThat(file).doesNotExist();
    }

    @Test
    void shouldMoveFileToFailedWithErrorFile() throws IOException {
        Path file = Files.writeString(inputDir.resolve("products.json"),"bad");
        Path moved = mover.moveToFailed(file, "bad file");

        assertThat(moved).isEqualTo(failedDir.resolve("products.json")).hasContent("bad");
        assertThat(failedDir.resolve("products.json.error")).exists().hasContent("bad file");
        assertThat(file).doesNotExist();
    }

    @Test
    void shouldOverwriteFileWhenSameFileFailsAgain() throws IOException {
        Files.writeString(failedDir.resolve("products.json.error"),"old error");
        Path file = Files.writeString(inputDir.resolve("products.json"),"bad");
        Path moved = mover.moveToFailed(file, "new error");

        assertThat(moved).hasContent("bad");
        assertThat(failedDir.resolve("products.json.error")).exists().hasContent("new error");
        assertThat(file).doesNotExist();
    }

}
