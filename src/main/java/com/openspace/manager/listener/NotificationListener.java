package com.openspace.manager.listener;

import com.openspace.manager.event.BookingConfirmedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class NotificationListener {

    private final SimpMessagingTemplate messagingTemplate;

    @RabbitListener(queues = "booking-notifications")
    public void handleBookingConfirmed(BookingConfirmedEvent event) {
        log.info("Received BookingConfirmedEvent for BookingId: {}", event.bookingId());
        
        // Notify frontend via WebSocket
        // We can send a specific message or just a generic update
        // Here we send a simplified structure or the event itself
        
        messagingTemplate.convertAndSend("/topic/bookings", Map.of(
            "type", "CONFIRMED",
            "bookingId", event.bookingId(),
            "deskId", event.deskId(),
            "userId", event.userId()
        ));
    }
}
