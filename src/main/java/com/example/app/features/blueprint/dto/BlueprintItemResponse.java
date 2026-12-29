package com.example.app.features.blueprint.dto;

import com.example.app.features.blueprint.entity.BlueprintItem;
import java.math.BigDecimal;

public record BlueprintItemResponse(
        Long id,
        Long productVariantId,
        BigDecimal positionX,
        BigDecimal positionY,
        BigDecimal positionZ,
        BigDecimal rotationY,
        BigDecimal scaleX,
        BigDecimal scaleY,
        BigDecimal scaleZ,
        Boolean isLocked
) {
    public static BlueprintItemResponse from(BlueprintItem item) {
        return new BlueprintItemResponse(
                item.getId(),
                item.getProductVariantId(),
                item.getPositionX(),
                item.getPositionY(),
                item.getPositionZ(),
                item.getRotationY(),
                item.getScaleX(),
                item.getScaleY(),
                item.getScaleZ(),
                item.getIsLocked()
        );
    }
}
