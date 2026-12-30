package com.example.app.features.catalog.controller;

import com.example.app.common.response.ApiResponse;
import com.example.app.features.catalog.dto.CategoryResponse;
import com.example.app.features.catalog.dto.ProductSummaryResponse;
import com.example.app.features.catalog.service.CatalogService;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/categories")
    public ApiResponse<List<CategoryResponse>> listCategories() {
        return ApiResponse.ok(catalogService.listCategories());
    }

    @GetMapping("/products")
    public ApiResponse<List<ProductSummaryResponse>> listProducts(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Boolean hasModel3d,
            @RequestParam(required = false) Boolean inStock,
            @RequestParam(required = false) String sort
    ) {
        return ApiResponse.ok(catalogService.listProducts(q, categoryId, maxPrice, hasModel3d, inStock, sort));
    }

    @GetMapping("/products/{id}")
    public ApiResponse<ProductSummaryResponse> getProduct(@PathVariable Long id) {
        return ApiResponse.ok(catalogService.getProductById(id));
    }
}
