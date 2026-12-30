package com.example.app.features.catalog.repository;

import com.example.app.features.catalog.entity.Product;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @EntityGraph(attributePaths = {"category"})
    List<Product> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = {"category"})
    Optional<Product> findWithCategoryById(Long id);
}
