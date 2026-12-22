package com.arokytska.catalog.parser;

import com.arokytska.catalog.config.JacksonConfig;
import com.arokytska.catalog.exception.UnsupportedFileFormatException;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

public class FileParserResolverTest {

    private final CsvFileParser csvFileParser = new CsvFileParser(new JacksonConfig().getCsvMapper(), new FileNameParser());
    private final JsonFileParser jsonFileParser = new JsonFileParser(new JsonMapper().builder().build());

    private final FileParserResolver resolver = new FileParserResolver(List.of(csvFileParser, jsonFileParser));

    @Test
    void shouldReturnCsvFileParser() {
        assertThat(resolver.getParser("csv")).isEqualTo(csvFileParser);
        assertThat(resolver.getParser("CSV")).isEqualTo(csvFileParser);
        assertThat(resolver.getParser(Path.of("products.csv"))).isEqualTo(csvFileParser);
        assertThat(resolver.getParser(Path.of("TEST_DATA.CSV"))).isEqualTo(csvFileParser);
    }

    @Test
    void shouldReturnJsonFileParser() {
        assertThat(resolver.getParser("json")).isEqualTo(jsonFileParser);
        assertThat(resolver.getParser("JSON")).isEqualTo(jsonFileParser);
        assertThat(resolver.getParser(Path.of("products.json"))).isEqualTo(jsonFileParser);
        assertThat(resolver.getParser(Path.of("TEST_DATA.JSON"))).isEqualTo(jsonFileParser);
    }

    @Test
    void shouldThrowUnsupportedFileFormatException() {
        assertThatThrownBy(() -> resolver.getParser("xml"))
                .isInstanceOf(UnsupportedFileFormatException.class)
                .hasMessageContaining("Unsupported file format")
                .hasMessageContaining("xml");

        assertThatThrownBy(() -> resolver.getParser("txt"))
                .isInstanceOf(UnsupportedFileFormatException.class)
                .hasMessageContaining("Unsupported file format")
                .hasMessageContaining("txt");

    }


}
