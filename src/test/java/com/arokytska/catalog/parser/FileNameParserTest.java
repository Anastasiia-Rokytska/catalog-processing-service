package com.arokytska.catalog.parser;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

public class FileNameParserTest {

    private final FileNameParser parser = new FileNameParser();

    @ParameterizedTest
    @ValueSource(strings = {
            "products_Partner-A_2026-13-13.csv",
            "products_PARTNER-B_2026-02-30.csv"
    })
    void shouldHasAValidDate(String filename) {
        assertThatThrownBy(() -> parser.parse(filename))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("does not have a valid date");
    }

    @Test
    void shouldParseFileThatMatchPattern() {
        FileNameMetadata metadata = parser.parse("products_PARTNER-B_2026-01-01.csv");
        assertThat(metadata.partnerId()).isEqualTo("PARTNER-B");
        assertThat(metadata.exportDate()).isEqualTo(LocalDate.parse("2026-01-01"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "catalog.csv",
            "products_Partner%_2026-01-01.csv",
            "products_PARTNER-B_2026-01-01",
            "products__2026-01-01.csv",
            "products_Partner-A__.csv",
            "products_PARTNER-A_02-20-2026.csv",
            "products_PARTNER-A_20-02-2026.csv",
    })
    void shouldRejectFileThatDoesNotMatchPatter(String filename) {
        assertThatThrownBy(() -> parser.parse(filename))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("does not match");
    }
}
