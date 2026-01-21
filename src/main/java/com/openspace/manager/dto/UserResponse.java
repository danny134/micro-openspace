package com.openspace.manager.dto;

public record UserResponse(
    Long id,
    String email,
    String role,
    Long companyId
) {}
