package com.example.app.features.blueprint.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record UpdateBlueprintItemRequest(
        @NotNull BigDecimal positionX,
        @NotNull BigDecimal positionY,
        @NotNull BigDecimal positionZ,
        @NotNull BigDecimal rotationY,
        @DecimalMin("0.1") @DecimalMax("10.0") BigDecimal scaleX,
        @DecimalMin("0.1") @DecimalMax("10.0") BigDecimal scaleY,
        @DecimalMin("0.1") @DecimalMax("10.0") BigDecimal scaleZ
) {
}
