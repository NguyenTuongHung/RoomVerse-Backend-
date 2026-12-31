package com.example.app.features.catalog.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CreateProductRequest(
        @NotNull Long categoryId,
        @NotBlank String name,
        String description,
        @NotNull @DecimalMin("0") BigDecimal price,
        BigDecimal widthCm,
        BigDecimal depthCm,
        BigDecimal heightCm,
        String colorName,
        String colorHex,
        String material,
        String imageUrl,
        @NotNull @Min(0) Integer initialStock
) {
}
