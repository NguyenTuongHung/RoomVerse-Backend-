package com.example.app.features.blueprint.service;

import com.example.app.common.exception.AppException;
import com.example.app.features.blueprint.dto.BlueprintItemResponse;
import com.example.app.features.blueprint.dto.BlueprintResponse;
import com.example.app.features.blueprint.dto.UpdateBlueprintItemRequest;
import com.example.app.features.blueprint.entity.BlueprintItem;
import com.example.app.features.blueprint.entity.RoomBlueprint;
import com.example.app.features.blueprint.repository.BlueprintItemRepository;
import com.example.app.features.blueprint.repository.RoomBlueprintRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BlueprintService {

    private final RoomBlueprintRepository roomBlueprintRepository;
    private final BlueprintItemRepository blueprintItemRepository;

    public BlueprintService(
            RoomBlueprintRepository roomBlueprintRepository,
            BlueprintItemRepository blueprintItemRepository
    ) {
        this.roomBlueprintRepository = roomBlueprintRepository;
        this.blueprintItemRepository = blueprintItemRepository;
    }

    @Transactional(readOnly = true)
    public BlueprintResponse getBlueprintById(Long id) {
        RoomBlueprint blueprint = roomBlueprintRepository.findWithItemsById(id)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "BLUEPRINT_NOT_FOUND", "Không tìm thấy bản thiết kế phòng"));
        return BlueprintResponse.from(blueprint);
    }

    @Transactional
    public BlueprintItemResponse updateItemTransform(Long blueprintId, Long itemId, UpdateBlueprintItemRequest request) {
        BlueprintItem item = blueprintItemRepository.findByIdAndBlueprintId(itemId, blueprintId)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "BLUEPRINT_ITEM_NOT_FOUND", "Không tìm thấy vật phẩm trong bản thiết kế"));

        if (Boolean.TRUE.equals(item.getIsLocked())) {
            throw new AppException(HttpStatus.CONFLICT, "BLUEPRINT_ITEM_LOCKED", "Vật phẩm đang bị khóa, không thể di chuyển");
        }

        item.setPositionX(request.positionX());
        item.setPositionY(request.positionY());
        item.setPositionZ(request.positionZ());
        item.setRotationY(request.rotationY());

        if (request.scaleX() != null) {
            item.setScaleX(request.scaleX());
        }
        if (request.scaleY() != null) {
            item.setScaleY(request.scaleY());
        }
        if (request.scaleZ() != null) {
            item.setScaleZ(request.scaleZ());
        }

        BlueprintItem saved = blueprintItemRepository.save(item);
        return BlueprintItemResponse.from(saved);
    }
}
