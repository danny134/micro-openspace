package com.openspace.manager.dto;

public record DeskResponse(
    Long id,
    String code,
    Double posX,
    Double posY,
    Integer width,
    Integer height,
    String type,
    String shape,
    Integer rotation,
    Boolean isActive,
    Long floorId
) {}
