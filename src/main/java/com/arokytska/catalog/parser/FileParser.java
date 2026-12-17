package com.arokytska.catalog.parser;

import com.arokytska.catalog.dto.ProductExportFileDto;

import java.nio.file.Path;

public interface FileParser {

    ProductExportFileDto parse(Path path);

    boolean supports(String extension);
}
