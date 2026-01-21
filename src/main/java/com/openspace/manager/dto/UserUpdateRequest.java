package com.openspace.manager.dto;

public record UserUpdateRequest(
    Long companyId,
    String role
) {}
