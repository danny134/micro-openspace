package com.openspace.manager.dto;

public record AuthResponse(
    String token,
    Long id,
    String email,
    String role,
    Long companyId
) {}
