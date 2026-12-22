package com.arokytska.catalog.parser;

import com.arokytska.catalog.model.ProductState;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CsvProductRow(@JsonProperty("Category") String category,
                            @JsonProperty("SKU") String sku,
                            @JsonProperty("Price") BigDecimal price,
                            @JsonProperty("Special To") LocalDate specialTo,
                            @JsonProperty("Special Price") BigDecimal specialPrice,
                            @JsonProperty("Special From") LocalDate specialFrom,
                            @JsonProperty("Name") String name,
                            @JsonProperty("Brand") String brand,
                            @JsonProperty("State") ProductState state,
                            @JsonProperty("Image URL") String imageUrl) {
}
