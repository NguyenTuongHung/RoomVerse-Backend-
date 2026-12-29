package com.example.app.features.blueprint.dto;

import com.example.app.features.blueprint.entity.RoomBlueprint;
import java.math.BigDecimal;
import java.util.List;

public record BlueprintResponse(
        Long id,
        String name,
        BigDecimal roomWidthM,
        BigDecimal roomDepthM,
        BigDecimal roomHeightM,
        String floorColorHex,
        String wallColorHex,
        Boolean isPublic,
        List<BlueprintItemResponse> items
) {
    public static BlueprintResponse from(RoomBlueprint blueprint) {
        return new BlueprintResponse(
                blueprint.getId(),
                blueprint.getName(),
                blueprint.getRoomWidthM(),
                blueprint.getRoomDepthM(),
                blueprint.getRoomHeightM(),
                blueprint.getFloorColorHex(),
                blueprint.getWallColorHex(),
                blueprint.getIsPublic(),
                blueprint.getItems().stream()
                        .map(BlueprintItemResponse::from)
                        .toList()
        );
    }
}
