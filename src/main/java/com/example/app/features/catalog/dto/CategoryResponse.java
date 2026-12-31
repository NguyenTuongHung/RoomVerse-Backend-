package com.example.app.features.catalog.dto;

import com.example.app.features.catalog.entity.Category;

public record CategoryResponse(
        Long id,
        Long parentId,
        String name,
        String slug,
        Integer sortOrder
) {
    public static CategoryResponse from(Category c) {
        return new CategoryResponse(c.getId(), c.getParentId(), c.getName(), c.getSlug(), c.getSortOrder());
    }
}
