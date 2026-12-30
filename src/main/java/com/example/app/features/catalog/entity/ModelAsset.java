package com.example.app.features.catalog.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "model_assets")
public class ModelAsset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "product_variant_id")
    private Long productVariantId;

    @Column(nullable = false, length = 20)
    private String format;

    @Column(name = "file_url", nullable = false, length = 500)
    private String fileUrl;

    @Column(name = "thumbnail_url", length = 500)
    private String thumbnailUrl;

    @Column(name = "default_scale", nullable = false, precision = 8, scale = 4)
    private BigDecimal defaultScale;

    @Column(name = "file_size_bytes")
    private Long fileSizeBytes;

    @Column(name = "license_type", length = 100)
    private String licenseType;

    @Column(name = "source_url", length = 500)
    private String sourceUrl;

    @Column(name = "is_default", nullable = false)
    private Boolean isDefault = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public Long getProductId() { return productId; }
    public Long getProductVariantId() { return productVariantId; }
    public String getFormat() { return format; }
    public String getFileUrl() { return fileUrl; }
    public String getThumbnailUrl() { return thumbnailUrl; }
    public BigDecimal getDefaultScale() { return defaultScale; }
    public Long getFileSizeBytes() { return fileSizeBytes; }
    public String getLicenseType() { return licenseType; }
    public String getSourceUrl() { return sourceUrl; }
    public Boolean getIsDefault() { return isDefault; }
}
