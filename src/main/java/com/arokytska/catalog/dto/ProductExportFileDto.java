package com.arokytska.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;

import java.time.Instant;
import java.util.List;

public record ProductExportFileDto(
        @NotBlank
        String partnerId,
        @PastOrPresent
        Instant exportDate,
        List<ProductDto> products) {

        public ProductExportFileDto {
                products = products == null ? List.of() : products;
        }
}
