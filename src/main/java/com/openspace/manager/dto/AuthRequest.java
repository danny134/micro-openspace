package com.openspace.manager.dto;

public record AuthRequest(String email, String password, String role) {}
