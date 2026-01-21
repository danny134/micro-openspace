package com.openspace.manager.dto;

import java.time.LocalDateTime;

public record BookingRequest(Long userId, Long deskId, LocalDateTime startTime, LocalDateTime endTime) {}
