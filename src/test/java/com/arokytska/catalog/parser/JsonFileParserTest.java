package com.arokytska.catalog.parser;

import com.arokytska.catalog.dto.ProductDto;
import com.arokytska.catalog.dto.ProductExportFileDto;
import com.arokytska.catalog.exception.JsonParsingException;
import com.arokytska.catalog.model.ProductState;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static com.arokytska.catalog.parser.CsvFileParserTest.resource;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class JsonFileParserTest {
    private static final String ALL_FIELDS = "json/valid_all_fields.json";
    private static final String EMPTY_OPTIONAL = "json/empty_optional.json";
    private static final String NULL_CONTENT = "json/null_content.json";
    private static final String NOT_EXIST = "json/not_exist.json";
    private static final String MALFORMED = "json/malformed.json";

    private final JsonFileParser parser = new JsonFileParser(JsonMapper.builder().findAndAddModules().build());

    @Test
    void shouldParseAllFields() {
        ProductExportFileDto dto = parser.parse(resource(ALL_FIELDS));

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
    void shouldLeaveOptionalFieldsNullWhenMissing() {
        ProductExportFileDto dto = parser.parse(resource(EMPTY_OPTIONAL));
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
    }

    @Test
    void shouldThrowJsonParsingExceptionWhenContentIsNull() {
        assertThatThrownBy(() -> parser.parse(resource(NULL_CONTENT))).
                isInstanceOf(JsonParsingException.class).
                hasMessageContaining("null_content.json").
                hasMessageContaining("no export object");
    }

    @Test
    void shouldThrowJsonParsingExceptionWhenFileMissing() {
        assertThatThrownBy(() -> parser.parse(Path.of(NOT_EXIST))).
                isInstanceOf(JsonParsingException.class).
                hasMessageContaining("not_exist.json");
    }

    @Test
    void shouldThrowJsonParsingExceptionWhenForMalformedJson() {
        assertThatThrownBy(() -> parser.parse(resource(MALFORMED))).
                isInstanceOf(JsonParsingException.class).
                hasMessageContaining("malformed.json");
    }

    @Test
    void shouldSupportJsonExtensionOnly() {
        assertThat(parser.supports("json")).isTrue();
        assertThat(parser.supports("JSON")).isTrue();
        assertThat(parser.supports("csv")).isFalse();
    }

}
