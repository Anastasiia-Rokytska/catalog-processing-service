package com.arokytska.catalog.parser;


import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class FileFormatTest {
    @Test
    void shouldHaveExtensions() {
        assertThat(FileFormat.CSV.extension()).isEqualTo("csv");
        assertThat(FileFormat.JSON.extension()).isEqualTo("json");
    }

    @Test
    void shouldMatchExtensionsIgnoringCase() {
        assertThat(FileFormat.CSV.matches("CSV")).isTrue();
        assertThat(FileFormat.CSV.matches("csv")).isTrue();
        assertThat(FileFormat.CSV.matches("Csv")).isTrue();
        assertThat(FileFormat.CSV.matches("json")).isFalse();
        assertThat(FileFormat.CSV.matches("")).isFalse();
    }
}
