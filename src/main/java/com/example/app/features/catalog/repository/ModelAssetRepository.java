package com.example.app.features.catalog.repository;

import com.example.app.features.catalog.entity.ModelAsset;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ModelAssetRepository extends JpaRepository<ModelAsset, Long> {
    List<ModelAsset> findByProductIdOrderByIsDefaultDescIdAsc(Long productId);
}
