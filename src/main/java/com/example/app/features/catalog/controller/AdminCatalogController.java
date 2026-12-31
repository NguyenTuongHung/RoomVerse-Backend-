package com.example.app.features.catalog.controller;

import com.example.app.common.response.ApiResponse;
import com.example.app.features.catalog.dto.CreateProductRequest;
import com.example.app.features.catalog.dto.ProductSummaryResponse;
import com.example.app.features.catalog.dto.UpdateInventoryRequest;
import com.example.app.features.catalog.dto.UpdateProductRequest;
import com.example.app.features.catalog.service.CatalogService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminCatalogController {

    private final CatalogService catalogService;

    public AdminCatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @PostMapping("/products")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProductSummaryResponse>> createProduct(
            @Valid @RequestBody CreateProductRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(catalogService.createProduct(request)));
    }

    @PutMapping("/products/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ProductSummaryResponse> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody UpdateProductRequest request
    ) {
        return ApiResponse.ok(catalogService.updateProduct(id, request));
    }

    @PatchMapping("/inventories/{variantId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String, Object>> updateInventory(
            @PathVariable Long variantId,
            @Valid @RequestBody UpdateInventoryRequest request
    ) {
        return ApiResponse.ok(catalogService.updateInventory(variantId, request));
    }
}
