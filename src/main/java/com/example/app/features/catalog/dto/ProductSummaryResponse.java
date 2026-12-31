package com.example.app.features.catalog.dto;

import java.math.BigDecimal;

public record ProductSummaryResponse(
        Long id,
        Long defaultVariantId,
        Long categoryId,
        String categoryName,
        String name,
        String slug,
        String description,
        BigDecimal price,
        BigDecimal widthCm,
        BigDecimal depthCm,
        BigDecimal heightCm,
        String sku,
        String colorName,
        String colorHex,
        String material,
        String imageUrl,
        int quantityOnHand,
        int quantityReserved,
        int availableQuantity,
        boolean hasModel3d,
        String modelUrl,
        String modelLicense
) {
}
