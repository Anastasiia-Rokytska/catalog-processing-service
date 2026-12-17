package com.arokytska.catalog.parser;

import com.arokytska.catalog.dto.ProductExportFileDto;
import com.arokytska.catalog.dto.ProductDto;
import com.arokytska.catalog.exception.CsvParsingException;
import com.arokytska.catalog.model.Category;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.MappingIterator;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.ObjectReader;
import tools.jackson.dataformat.csv.CsvSchema;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZoneOffset;
import java.util.List;

@Slf4j
@Component
public class CsvFileParser implements FileParser {
    private static final CsvSchema SCHEMA = CsvSchema.emptySchema().withHeader();

    private final ObjectReader rowReader;
    private final FileNameParser fileNameParser;

    public CsvFileParser(@Qualifier("csvObjectMapper") ObjectMapper csvMapper, FileNameParser fileNameParser) {
        this.rowReader = csvMapper.readerFor(CsvProductRow.class).with(SCHEMA);
        this.fileNameParser = fileNameParser;
    }

    @Override
    public boolean supports(String extension) {
        return FileFormat.CSV.matches(extension);
    }

    @Override
    public ProductExportFileDto parse(Path path) {
        String filename = path.getFileName().toString();
        log.info("Trying to parse {}", filename);
        try {
            FileNameMetadata metadata = fileNameParser.parse(filename);
            List<CsvProductRow> rows = readRows(path);
            List<ProductDto> products = rows.stream().map(CsvFileParser::toProductDto).toList();
            return new ProductExportFileDto(
                    metadata.partnerId(),
                    metadata.exportDate().atStartOfDay(ZoneOffset.UTC).toInstant(),
                    products);
        } catch (IOException | JacksonException | IllegalArgumentException ex) {
            throw new CsvParsingException(filename, ex);
        }
    }

    private static ProductDto toProductDto(CsvProductRow row) {
        String category = row.category() == null ? "" : row.category().strip();
        return new ProductDto(
                row.name(),
                row.sku(),
                row.price(),
                row.specialPrice(),
                row.specialFrom(),
                row.specialTo(),
                row.state(),
                row.brand(),
                category.isEmpty() ? List.of() : List.of(category),
                row.imageUrl());
    }

    private List<CsvProductRow> readRows(Path path) throws IOException {
        try (InputStream in = Files.newInputStream(path);
             MappingIterator<CsvProductRow> rows = rowReader.readValues(in)) {
            return rows.readAll();
        }
    }
}
