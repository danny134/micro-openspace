package com.openspace.manager.service;

import com.openspace.manager.dto.DeskRequest;
import com.openspace.manager.dto.DeskResponse;
import com.openspace.manager.model.Desk;
import com.openspace.manager.repository.DeskRepository;
import com.openspace.manager.repository.FloorRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DeskService {

    private final DeskRepository deskRepository;
    private final FloorRepository floorRepository;

    public List<DeskResponse> getAllDesks() {
        return deskRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Cacheable(value = "desksByFloor", key = "#floorId")
    public List<DeskResponse> getDesksByFloor(Long floorId) {
        return floorRepository.findById(floorId)
                .map(floor -> floor.getDesks().stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList()))
                .orElseThrow(() -> new EntityNotFoundException("Floor not found"));
    }

    @Transactional
    @CacheEvict(value = "desksByFloor", key = "#request.floorId()")
    public DeskResponse createDesk(DeskRequest request) {
        com.openspace.manager.model.Floor floor = floorRepository.findById(request.floorId())
                .orElseThrow(() -> new EntityNotFoundException("Floor not found"));

        Desk desk = Desk.builder()
                .code(request.code())
                .posX(request.posX())
                .posY(request.posY())
                .width(request.width())
                .height(request.height())
                .type(request.type() != null ? request.type() : "DESK")
                .shape(request.shape() != null ? request.shape() : "RECTANGLE")
                .rotation(request.rotation() != null ? request.rotation() : 0)
                .isActive(request.isActive() != null ? request.isActive() : true)
                .floor(floor)
                .build();

        Desk saved = deskRepository.save(desk);
        return mapToResponse(saved);
    }

    @Transactional
    @CacheEvict(value = "desksByFloor", allEntries = true)
    public DeskResponse updateDesk(Long id, DeskRequest request) {
        Desk desk = deskRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Desk not found"));

        if (request.code() != null) desk.setCode(request.code());
        if (request.posX() != null) desk.setPosX(request.posX());
        if (request.posY() != null) desk.setPosY(request.posY());
        if (request.width() != null) desk.setWidth(request.width());
        if (request.height() != null) desk.setHeight(request.height());
        if (request.type() != null) desk.setType(request.type());
        if (request.shape() != null) desk.setShape(request.shape());
        if (request.rotation() != null) desk.setRotation(request.rotation());
        if (request.isActive() != null) desk.setIsActive(request.isActive());

        if (request.floorId() != null) {
            com.openspace.manager.model.Floor floor = floorRepository.findById(request.floorId())
                    .orElseThrow(() -> new EntityNotFoundException("Floor not found"));
            desk.setFloor(floor);
        }

        Desk updated = deskRepository.save(desk);
        return mapToResponse(updated);
    }

    @Transactional
    @CacheEvict(value = "desksByFloor", allEntries = true)
    public void deleteDesk(Long id) {
        if (!deskRepository.existsById(id)) {
            throw new EntityNotFoundException("Desk not found");
        }
        deskRepository.deleteById(id);
    }

    private DeskResponse mapToResponse(Desk desk) {
        return new DeskResponse(
                desk.getId(),
                desk.getCode(),
                desk.getPosX(),
                desk.getPosY(),
                desk.getWidth(),
                desk.getHeight(),
                desk.getType(),
                desk.getShape(),
                desk.getRotation(),
                desk.getIsActive(),
                desk.getFloor() != null ? desk.getFloor().getId() : null
        );
    }
}


