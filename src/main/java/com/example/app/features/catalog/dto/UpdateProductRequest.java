package com.example.app.features.catalog.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record UpdateProductRequest(
        @NotNull Long categoryId,
        @NotBlank String name,
        String description,
        @NotNull @DecimalMin("0") BigDecimal price,
        BigDecimal widthCm,
        BigDecimal depthCm,
        BigDecimal heightCm,
        String material,
        String imageUrl
) {
}
