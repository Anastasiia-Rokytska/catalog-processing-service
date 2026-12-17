package com.arokytska.catalog.parser;

import com.arokytska.catalog.dto.ProductExportFileDto;
import com.arokytska.catalog.exception.JsonParsingException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Slf4j
@Component
@AllArgsConstructor
public class JsonFileParser implements FileParser {

    private final JsonMapper jsonMapper;

    @Override
    public boolean supports(String extension) {
        return FileFormat.JSON.matches(extension);
    }

    @Override
    public ProductExportFileDto parse(Path path) {
        try {
            log.info("Trying to read: {}", path.getFileName().toString());
            String content = Files.readString(path);
            ProductExportFileDto dto = jsonMapper.readValue(content, ProductExportFileDto.class);
            if (dto == null) {
                log.error("Error while parsing {}", path.getFileName().toString());
                throw new JsonParsingException(path.getFileName().toString(),
                        new IllegalArgumentException("File contains no export objects"));
            }
            log.info("Parsed object {}", dto);
            return dto;
        } catch (IOException | JacksonException ex) {
            log.error(ex.getMessage());
            throw new JsonParsingException(path.getFileName().toString(), ex);
        }
    }
}
