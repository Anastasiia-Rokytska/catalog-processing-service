package com.arokytska.catalog.scaner;

import com.arokytska.catalog.scanner.DirectoryFileScanner;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class DirectoryFileScannerTest {
    private final DirectoryFileScanner scanner = new DirectoryFileScanner();

    @TempDir
    Path inputDir;

    @Test
    void shouldBuildCorrectGLOB() {
        assertThat(DirectoryFileScanner.GLOB).isEqualTo("*.{json,csv}");
    }

    @Test
    void shouldReturnOnlyCsvAndJsonFilesSortedByName() throws IOException {
        Files.createFile(inputDir.resolve("products_PARTNER-B_2026-03-20.csv"));
        Files.createFile(inputDir.resolve("b.json"));
        Files.createFile(inputDir.resolve("a.json"));
        Files.createFile(inputDir.resolve("notes.txt"));
        Files.createFile(inputDir.resolve("products.xml"));
        Files.createFile(inputDir.resolve("a.json.error"));

        List<Path> files = scanner.scan(inputDir);

        assertThat(files).extracting(file -> file.getFileName().toString())
                .containsExactly("a.json", "b.json", "products_PARTNER-B_2026-03-20.csv");
    }

    @Test
    void shouldIgnoreNestedFilesAndDirectories() throws IOException {
        Path subdir = Files.createDirectory(inputDir.resolve("archive.json"));
        Files.createFile(subdir.resolve("nested.json"));
        Files.createFile(inputDir.resolve("test.json"));

        List<Path> files = scanner.scan(inputDir);
        assertThat(files).extracting(file -> file.getFileName().toString()).containsExactly("test.json");
    }

    @Test
    void shouldReturnEmptyListWhenFolderEmpty() throws IOException {
        List<Path> files = scanner.scan(inputDir);
        assertThat(files).isEmpty();
    }

    @Test
    void shouldThrowNoSuchFileExceptionWhenFolderMissing() {
        assertThatThrownBy(() -> scanner.scan(inputDir.resolve("missing")))
                .isInstanceOf(NoSuchFileException.class);
    }
}
