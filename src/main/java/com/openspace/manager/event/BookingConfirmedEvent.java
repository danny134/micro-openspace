package com.openspace.manager.event;

import java.time.LocalDateTime;

public record BookingConfirmedEvent(
    Long bookingId,
    Long userId,
    Long deskId,
    LocalDateTime time
) {}
