package com.openspace.manager.dto;

import java.time.LocalDateTime;

import com.openspace.manager.model.Booking.BookingStatus;

public record BookingResponse(Long id, Long userId, String deskCode, LocalDateTime startTime, LocalDateTime endTime, BookingStatus status) {}
