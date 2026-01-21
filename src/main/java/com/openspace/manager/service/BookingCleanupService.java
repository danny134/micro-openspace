package com.openspace.manager.service;

import com.openspace.manager.model.Booking;
import com.openspace.manager.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BookingCleanupService {

    private final BookingRepository bookingRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void cleanupExpiredBookings() {
        LocalDateTime fiveMinutesAgo = LocalDateTime.now().minusMinutes(5);
        
        List<Booking> expiredBookings = bookingRepository.findExpiredPendingBookings(
                Booking.BookingStatus.PENDING, fiveMinutesAgo);

        for (Booking booking : expiredBookings) {
            System.out.println("Expiring booking " + booking.getId());
            bookingRepository.delete(booking);
            
            messagingTemplate.convertAndSend("/topic/bookings",
                (Object) Map.of("type", "UNLOCK", "bookingId", booking.getId(), "deskId", booking.getDesk().getId()));
        }
    }
}
