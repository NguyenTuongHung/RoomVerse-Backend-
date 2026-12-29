package com.example.app.features.blueprint.repository;

import com.example.app.features.blueprint.entity.BlueprintItem;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BlueprintItemRepository extends JpaRepository<BlueprintItem, Long> {

    Optional<BlueprintItem> findByIdAndBlueprintId(Long id, Long blueprintId);
}
