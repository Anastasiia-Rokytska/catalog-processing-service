package com.arokytska.catalog.parser;

import com.arokytska.catalog.config.JacksonConfig;
import com.arokytska.catalog.dto.ProductDto;
import com.arokytska.catalog.dto.ProductExportFileDto;
import com.arokytska.catalog.exception.CsvParsingException;
import com.arokytska.catalog.model.ProductState;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class CsvFileParserTest {
    private static final String ALL_FIELDS = "csv/all-fields/products_PARTNER-A_2026-03-23.csv";
    private static final String MULTIPLE_ROWS = "csv/multiple-rows/products_PARTNER-A_2026-03-23.csv";
    private static final String EMPTY_OPTIONAL = "csv/empty-optional/products_PARTNER-B_2026-03-23.csv";
    private static final String REORDERED_COLUMNS = "csv/reordered-columns/products_PARTNER-A_2026-03-23.csv";
    private static final String WITH_BOM = "csv/bom/products_PARTNER-A_2026-03-23.csv";
    private static final String BAD_VALUE = "csv/bad-value/products_PARTNER-A_2026-03-23.csv";
    private static final String BAD_FILE_NAME = "csv/bad-file-name/catalog.csv";

    private final CsvFileParser csvFileParser = new CsvFileParser(new JacksonConfig().getCsvMapper(), new FileNameParser());


    @Test
    void shouldParseAllFields() {
        ProductExportFileDto dto = csvFileParser.parse(resource(ALL_FIELDS));

        assertThat(dto.products().size()).isEqualTo(1);

        ProductDto product = dto.products().getFirst();
        assertThat(product.name()).isEqualTo("Apple Fruit");
        assertThat(product.sku()).isEqualTo("802999");
        assertThat(product.price()).isEqualByComparingTo(new BigDecimal("41238.0"));
        assertThat(product.specialPrice()).isEqualByComparingTo(new BigDecimal("35000.0"));
        assertThat(product.specialFrom()).isEqualTo(LocalDate.parse("2026-03-01"));
        assertThat(product.specialTo()).isEqualTo(LocalDate.parse("2026-04-01"));
        assertThat(product.state()).isEqualTo(ProductState.ACTIVE);
        assertThat(product.brand()).isEqualTo("Shelf 3");
        assertThat(product.categories()).isEqualTo(List.of("Golden apple Bundles"));
        assertThat(product.imageUrl()).isEqualTo("https://img.example.com/apple.jpg");
    }

    @Test
    void shouldTakePartnerIdAndExportDateFromFile() {
        ProductExportFileDto dto = csvFileParser.parse(resource(ALL_FIELDS));

        assertThat(dto.partnerId()).isEqualTo("PARTNER-A");
        assertThat(dto.exportDate()).isEqualTo(Instant.parse("2026-03-23T00:00:00Z"));
    }

    @Test
    void shouldParseMultipleRowsInFileOrder() {
        ProductExportFileDto dto = csvFileParser.parse(resource(MULTIPLE_ROWS));

        assertThat(dto.products()).extracting(ProductDto::sku)
                .containsExactly(
                        "000000001",
                        "802999",
                        "151855",
                        "966857");

        assertThat(dto.products()).extracting(ProductDto::categories)
                .containsExactly(
                        List.of("Fruits"),
                        List.of("Golden apple Bundles"),
                        List.of("Red apples"),
                        List.of("Drinks"));
    }

    @Test
    void shouldTurnEmptyCellsIntoNullBlankAndEmptyList() {
        ProductExportFileDto dto = csvFileParser.parse(resource(EMPTY_OPTIONAL));
        ProductDto product = dto.products().getFirst();
        assertThat(product.name()).isEqualTo("Banana Fruit");
        assertThat(product.sku()).isEqualTo("000000001");
        assertThat(product.price()).isEqualByComparingTo(new BigDecimal("180.0"));
        assertThat(product.specialPrice()).isNull();
        assertThat(product.specialTo()).isNull();
        assertThat(product.specialFrom()).isNull();
        assertThat(product.state()).isEqualTo(ProductState.INACTIVE);
        assertThat(product.brand()).isNull();
        assertThat(product.categories()).isEmpty();
        assertThat(product.imageUrl()).isNull();

        ProductDto watermelon = dto.products().get(1);
        assertThat(watermelon.categories()).isEmpty();
    }

    @Test
    void shouldMatchByHeaderColumnsNameNotByPosition() {
        ProductDto fromReordered = csvFileParser.parse(resource(REORDERED_COLUMNS)).products().getFirst();
        ProductDto fromOriginal = csvFileParser.parse(resource(ALL_FIELDS)).products().getFirst();
        assertThat(fromReordered).isEqualTo(fromOriginal);
    }

    @Test
    void shouldIgnoreUtf8BomBeforeHeader() {
        ProductDto withBom = csvFileParser.parse(resource(WITH_BOM)).products().getFirst();
        ProductDto fromOriginal = csvFileParser.parse(resource(ALL_FIELDS)).products().getFirst();

        assertThat(withBom.name()).isEqualTo("Apple Fruit");
        assertThat(withBom).isEqualTo(fromOriginal);
    }

    @Test
    void shouldThrowCsvParsingExceptionForBadValue() {
        assertThatThrownBy(() -> csvFileParser.parse(resource(BAD_VALUE)))
                .isInstanceOf(CsvParsingException.class)
                .hasMessageContaining("products_PARTNER-A_2026-03-23.csv");
    }

    @Test
    void shouldThrowCsvParsingExceptionForBadFileName() {
        assertThatThrownBy(() -> csvFileParser.parse(resource(BAD_FILE_NAME)))
                .isInstanceOf(CsvParsingException.class)
                .hasMessageContaining("catalog.csv")
                .hasCauseInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldSupportCsvExtensionOnly() {
        assertThat(csvFileParser.supports("csv")).isTrue();
        assertThat(csvFileParser.supports("CSV")).isTrue();
        assertThat(csvFileParser.supports("json")).isFalse();
    }

    static Path resource(String name) {
        try {
            return Path.of(Objects.requireNonNull(
                    CsvFileParserTest.class.getResource("/test-data/parser/" + name), name).toURI());
        } catch (URISyntaxException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
