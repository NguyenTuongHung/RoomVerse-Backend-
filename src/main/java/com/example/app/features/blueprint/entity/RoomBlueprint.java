package com.example.app.features.blueprint.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "room_blueprints")
public class RoomBlueprint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(name = "room_width_m", nullable = false, precision = 6, scale = 2)
    private BigDecimal roomWidthM;

    @Column(name = "room_depth_m", nullable = false, precision = 6, scale = 2)
    private BigDecimal roomDepthM;

    @Column(name = "room_height_m", nullable = false, precision = 6, scale = 2)
    private BigDecimal roomHeightM;

    @Column(name = "floor_color_hex", nullable = false, length = 7)
    private String floorColorHex;

    @Column(name = "wall_color_hex", nullable = false, length = 7)
    private String wallColorHex;

    @Column(name = "thumbnail_url", length = 500)
    private String thumbnailUrl;

    @Column(name = "is_public", nullable = false)
    private Boolean isPublic = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "blueprint", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<BlueprintItem> items = new ArrayList<>();

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getRoomWidthM() { return roomWidthM; }
    public void setRoomWidthM(BigDecimal roomWidthM) { this.roomWidthM = roomWidthM; }
    public BigDecimal getRoomDepthM() { return roomDepthM; }
    public void setRoomDepthM(BigDecimal roomDepthM) { this.roomDepthM = roomDepthM; }
    public BigDecimal getRoomHeightM() { return roomHeightM; }
    public void setRoomHeightM(BigDecimal roomHeightM) { this.roomHeightM = roomHeightM; }
    public String getFloorColorHex() { return floorColorHex; }
    public void setFloorColorHex(String floorColorHex) { this.floorColorHex = floorColorHex; }
    public String getWallColorHex() { return wallColorHex; }
    public void setWallColorHex(String wallColorHex) { this.wallColorHex = wallColorHex; }
    public String getThumbnailUrl() { return thumbnailUrl; }
    public void setThumbnailUrl(String thumbnailUrl) { this.thumbnailUrl = thumbnailUrl; }
    public Boolean getIsPublic() { return isPublic; }
    public void setIsPublic(Boolean isPublic) { this.isPublic = isPublic; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public List<BlueprintItem> getItems() { return items; }
}
