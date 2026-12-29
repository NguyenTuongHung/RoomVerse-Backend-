package com.example.app.features.blueprint.repository;

import com.example.app.features.blueprint.entity.RoomBlueprint;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomBlueprintRepository extends JpaRepository<RoomBlueprint, Long> {

    @EntityGraph(attributePaths = {"items"})
    Optional<RoomBlueprint> findWithItemsById(Long id);
}
