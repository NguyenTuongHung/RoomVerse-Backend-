package com.example.app.features.catalog.service;

import com.example.app.common.exception.AppException;
import com.example.app.features.catalog.dto.CategoryResponse;
import com.example.app.features.catalog.dto.CreateProductRequest;
import com.example.app.features.catalog.dto.ProductSummaryResponse;
import com.example.app.features.catalog.dto.UpdateInventoryRequest;
import com.example.app.features.catalog.dto.UpdateProductRequest;
import com.example.app.features.catalog.entity.Category;
import com.example.app.features.catalog.entity.Inventory;
import com.example.app.features.catalog.entity.ModelAsset;
import com.example.app.features.catalog.entity.Product;
import com.example.app.features.catalog.entity.ProductVariant;
import com.example.app.features.catalog.repository.CategoryRepository;
import com.example.app.features.catalog.repository.InventoryRepository;
import com.example.app.features.catalog.repository.ModelAssetRepository;
import com.example.app.features.catalog.repository.ProductRepository;
import com.example.app.features.catalog.repository.ProductVariantRepository;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CatalogService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final InventoryRepository inventoryRepository;
    private final ModelAssetRepository modelAssetRepository;

    public CatalogService(
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            ProductVariantRepository variantRepository,
            InventoryRepository inventoryRepository,
            ModelAssetRepository modelAssetRepository
    ) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
        this.inventoryRepository = inventoryRepository;
        this.modelAssetRepository = modelAssetRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> listCategories() {
        return categoryRepository.findByIsActiveTrueOrderBySortOrderAsc().stream()
                .map(CategoryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductSummaryResponse> listProducts(
            String q,
            Long categoryId,
            BigDecimal maxPrice,
            Boolean hasModel3d,
            Boolean inStock,
            String sort
    ) {
        Map<Long, ProductVariant> defaultVariantByProduct = new HashMap<>();
        for (ProductVariant v : variantRepository.findByIsActiveTrueOrderByIdAsc()) {
            defaultVariantByProduct.putIfAbsent(v.getProduct().getId(), v);
        }

        Map<Long, Inventory> inventoryByVariant = new HashMap<>();
        for (Inventory inv : inventoryRepository.findAll()) {
            inventoryByVariant.put(inv.getProductVariantId(), inv);
        }

        Map<Long, ModelAsset> defaultModelByProduct = new HashMap<>();
        for (ModelAsset asset : modelAssetRepository.findAll()) {
            defaultModelByProduct.putIfAbsent(asset.getProductId(), asset);
        }

        String normalizedQ = q == null ? "" : q.trim().toLowerCase();

        Stream<ProductSummaryResponse> stream = productRepository.findAllByOrderByIdAsc().stream()
                .map(p -> toSummary(p, defaultVariantByProduct.get(p.getId()), inventoryByVariant, defaultModelByProduct.get(p.getId())));

        if (!normalizedQ.isEmpty()) {
            stream = stream.filter(p ->
                    p.name().toLowerCase().contains(normalizedQ)
                            || p.categoryName().toLowerCase().contains(normalizedQ)
                            || (p.material() != null && p.material().toLowerCase().contains(normalizedQ))
            );
        }
        if (categoryId != null) {
            stream = stream.filter(p -> p.categoryId().equals(categoryId));
        }
        if (maxPrice != null) {
            stream = stream.filter(p -> p.price().compareTo(maxPrice) <= 0);
        }
        if (Boolean.TRUE.equals(hasModel3d)) {
            stream = stream.filter(ProductSummaryResponse::hasModel3d);
        }
        if (Boolean.TRUE.equals(inStock)) {
            stream = stream.filter(p -> p.availableQuantity() > 0);
        }

        Comparator<ProductSummaryResponse> comparator = switch (sort == null ? "popular" : sort) {
            case "price_asc" -> Comparator.comparing(ProductSummaryResponse::price);
            case "price_desc" -> Comparator.comparing(ProductSummaryResponse::price).reversed();
            case "newest" -> Comparator.comparing(ProductSummaryResponse::id).reversed();
            default -> Comparator.comparing(ProductSummaryResponse::id);
        };

        return stream.sorted(comparator).toList();
    }

    @Transactional(readOnly = true)
    public ProductSummaryResponse getProductById(Long id) {
        Product product = productRepository.findWithCategoryById(id)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND", "Không tìm thấy sản phẩm"));
        ProductVariant variant = variantRepository.findByProductIdOrderByIdAsc(id).stream().findFirst().orElse(null);
        Map<Long, Inventory> invMap = new HashMap<>();
        if (variant != null) {
            inventoryRepository.findByProductVariantId(variant.getId())
                    .ifPresent(inv -> invMap.put(variant.getId(), inv));
        }
        ModelAsset model = modelAssetRepository.findByProductIdOrderByIsDefaultDescIdAsc(id).stream().findFirst().orElse(null);
        return toSummary(product, variant, invMap, model);
    }

    @Transactional
    public ProductSummaryResponse createProduct(CreateProductRequest request) {
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "CATEGORY_NOT_FOUND", "Không tìm thấy danh mục"));

        long suffix = System.currentTimeMillis() % 100000;
        String baseSlug = request.name().trim().toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        if (baseSlug.isEmpty()) baseSlug = "san-pham";

        Product product = new Product();
        product.setCategory(category);
        product.setName(request.name().trim());
        product.setSlug(baseSlug + "-" + suffix);
        product.setDescription(request.description());
        product.setBasePrice(request.price());
        product.setWidthCm(request.widthCm());
        product.setDepthCm(request.depthCm());
        product.setHeightCm(request.heightCm());
        product.setStatus("ACTIVE");
        Product savedProduct = productRepository.save(product);

        ProductVariant variant = new ProductVariant();
        variant.setProduct(savedProduct);
        variant.setSku("SKU-" + savedProduct.getId() + "-" + suffix);
        variant.setName(savedProduct.getName());
        variant.setColorName(request.colorName() != null && !request.colorName().isBlank() ? request.colorName() : "Mặc định");
        variant.setColorHex(request.colorHex() != null && !request.colorHex().isBlank() ? request.colorHex() : "#C29B72");
        variant.setMaterial(request.material() != null && !request.material().isBlank() ? request.material() : "Gỗ sồi");
        variant.setPrice(request.price());
        variant.setImageUrl(request.imageUrl());
        variant.setIsActive(true);
        ProductVariant savedVariant = variantRepository.save(variant);

        Inventory inv = new Inventory();
        inv.setProductVariantId(savedVariant.getId());
        inv.setQuantityOnHand(request.initialStock());
        inv.setQuantityReserved(0);
        inv.setReorderThreshold(5);
        Inventory savedInv = inventoryRepository.save(inv);

        return toSummary(savedProduct, savedVariant, Map.of(savedVariant.getId(), savedInv), null);
    }

    @Transactional
    public ProductSummaryResponse updateProduct(Long productId, UpdateProductRequest request) {
        Product product = productRepository.findWithCategoryById(productId)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND", "Không tìm thấy sản phẩm"));
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "CATEGORY_NOT_FOUND", "Không tìm thấy danh mục"));

        product.setCategory(category);
        product.setName(request.name().trim());
        product.setDescription(request.description());
        product.setBasePrice(request.price());
        product.setWidthCm(request.widthCm());
        product.setDepthCm(request.depthCm());
        product.setHeightCm(request.heightCm());
        Product savedProduct = productRepository.save(product);

        ProductVariant variant = variantRepository.findByProductIdOrderByIdAsc(productId).stream().findFirst().orElse(null);
        if (variant != null) {
            variant.setName(savedProduct.getName());
            variant.setPrice(request.price());
            if (request.material() != null && !request.material().isBlank()) {
                variant.setMaterial(request.material());
            }
            if (request.imageUrl() != null && !request.imageUrl().isBlank()) {
                variant.setImageUrl(request.imageUrl());
            }
            variantRepository.save(variant);
        }

        Map<Long, Inventory> invMap = new HashMap<>();
        if (variant != null) {
            inventoryRepository.findByProductVariantId(variant.getId())
                    .ifPresent(inv -> invMap.put(variant.getId(), inv));
        }
        ModelAsset model = modelAssetRepository.findByProductIdOrderByIsDefaultDescIdAsc(productId).stream().findFirst().orElse(null);
        return toSummary(savedProduct, variant, invMap, model);
    }

    @Transactional
    public Map<String, Object> updateInventory(Long variantId, UpdateInventoryRequest request) {
        Inventory inv = inventoryRepository.findByProductVariantId(variantId)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "INVENTORY_NOT_FOUND", "Không tìm thấy tồn kho của biến thể"));
        if (request.quantityOnHand() < inv.getQuantityReserved()) {
            throw new AppException(
                    HttpStatus.CONFLICT,
                    "INVALID_STOCK_QUANTITY",
                    "Số lượng tồn kho không thể nhỏ hơn số lượng đang giữ (" + inv.getQuantityReserved() + ")"
            );
        }
        inv.setQuantityOnHand(request.quantityOnHand());
        Inventory saved = inventoryRepository.save(inv);
        return Map.of(
                "productVariantId", saved.getProductVariantId(),
                "quantityOnHand", saved.getQuantityOnHand(),
                "quantityReserved", saved.getQuantityReserved(),
                "availableQuantity", saved.getAvailableQuantity()
        );
    }

    private ProductSummaryResponse toSummary(
            Product p,
            ProductVariant v,
            Map<Long, Inventory> invMap,
            ModelAsset model
    ) {
        Inventory inv = v != null ? invMap.get(v.getId()) : null;
        int onHand = inv != null ? inv.getQuantityOnHand() : 0;
        int reserved = inv != null ? inv.getQuantityReserved() : 0;
        int available = inv != null ? inv.getAvailableQuantity() : 0;
        BigDecimal price = v != null ? v.getPrice() : p.getBasePrice();

        return new ProductSummaryResponse(
                p.getId(),
                v != null ? v.getId() : null,
                p.getCategory().getId(),
                p.getCategory().getName(),
                p.getName(),
                p.getSlug(),
                p.getDescription(),
                price,
                p.getWidthCm(),
                p.getDepthCm(),
                p.getHeightCm(),
                v != null ? v.getSku() : null,
                v != null ? v.getColorName() : null,
                v != null ? v.getColorHex() : "#C29B72",
                v != null ? v.getMaterial() : null,
                v != null ? v.getImageUrl() : null,
                onHand,
                reserved,
                available,
                model != null,
                model != null ? model.getFileUrl() : null,
                model != null ? model.getLicenseType() : null
        );
    }
}
