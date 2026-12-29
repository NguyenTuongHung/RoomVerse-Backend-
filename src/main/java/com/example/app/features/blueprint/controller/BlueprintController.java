package com.example.app.features.blueprint.controller;

import com.example.app.common.response.ApiResponse;
import com.example.app.features.blueprint.dto.BlueprintItemResponse;
import com.example.app.features.blueprint.dto.BlueprintResponse;
import com.example.app.features.blueprint.dto.UpdateBlueprintItemRequest;
import com.example.app.features.blueprint.service.BlueprintService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/blueprints")
public class BlueprintController {

    private final BlueprintService blueprintService;

    public BlueprintController(BlueprintService blueprintService) {
        this.blueprintService = blueprintService;
    }

    @GetMapping("/{id}")
    public ApiResponse<BlueprintResponse> getBlueprint(@PathVariable Long id) {
        return ApiResponse.ok(blueprintService.getBlueprintById(id));
    }

    @PutMapping("/{blueprintId}/items/{itemId}")
    public ApiResponse<BlueprintItemResponse> updateItemTransform(
            @PathVariable Long blueprintId,
            @PathVariable Long itemId,
            @Valid @RequestBody UpdateBlueprintItemRequest request
    ) {
        return ApiResponse.ok(blueprintService.updateItemTransform(blueprintId, itemId, request));
    }
}
