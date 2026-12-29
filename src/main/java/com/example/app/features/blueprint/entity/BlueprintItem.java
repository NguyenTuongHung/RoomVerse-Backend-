package com.example.app.features.blueprint.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "blueprint_items")
public class BlueprintItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "blueprint_id", nullable = false)
    private RoomBlueprint blueprint;

    @Column(name = "product_variant_id", nullable = false)
    private Long productVariantId;

    @Column(name = "position_x", nullable = false, precision = 8, scale = 3)
    private BigDecimal positionX;

    @Column(name = "position_y", nullable = false, precision = 8, scale = 3)
    private BigDecimal positionY;

    @Column(name = "position_z", nullable = false, precision = 8, scale = 3)
    private BigDecimal positionZ;

    @Column(name = "rotation_y", nullable = false, precision = 8, scale = 4)
    private BigDecimal rotationY;

    @Column(name = "scale_x", nullable = false, precision = 6, scale = 3)
    private BigDecimal scaleX;

    @Column(name = "scale_y", nullable = false, precision = 6, scale = 3)
    private BigDecimal scaleY;

    @Column(name = "scale_z", nullable = false, precision = 6, scale = 3)
    private BigDecimal scaleZ;

    @Column(name = "is_locked", nullable = false)
    private Boolean isLocked = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public RoomBlueprint getBlueprint() { return blueprint; }
    public void setBlueprint(RoomBlueprint blueprint) { this.blueprint = blueprint; }
    public Long getProductVariantId() { return productVariantId; }
    public void setProductVariantId(Long productVariantId) { this.productVariantId = productVariantId; }
    public BigDecimal getPositionX() { return positionX; }
    public void setPositionX(BigDecimal positionX) { this.positionX = positionX; }
    public BigDecimal getPositionY() { return positionY; }
    public void setPositionY(BigDecimal positionY) { this.positionY = positionY; }
    public BigDecimal getPositionZ() { return positionZ; }
    public void setPositionZ(BigDecimal positionZ) { this.positionZ = positionZ; }
    public BigDecimal getRotationY() { return rotationY; }
    public void setRotationY(BigDecimal rotationY) { this.rotationY = rotationY; }
    public BigDecimal getScaleX() { return scaleX; }
    public void setScaleX(BigDecimal scaleX) { this.scaleX = scaleX; }
    public BigDecimal getScaleY() { return scaleY; }
    public void setScaleY(BigDecimal scaleY) { this.scaleY = scaleY; }
    public BigDecimal getScaleZ() { return scaleZ; }
    public void setScaleZ(BigDecimal scaleZ) { this.scaleZ = scaleZ; }
    public Boolean getIsLocked() { return isLocked; }
    public void setIsLocked(Boolean isLocked) { this.isLocked = isLocked; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
