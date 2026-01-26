package com.openspace.manager.service;

import com.openspace.manager.dto.BookingRequest;
import com.openspace.manager.dto.BookingResponse;
import com.openspace.manager.event.BookingConfirmedEvent;
import com.openspace.manager.model.Booking;
import com.openspace.manager.model.Desk;
import com.openspace.manager.model.User;
import com.openspace.manager.repository.BookingRepository;
import com.openspace.manager.repository.DeskRepository;
import com.openspace.manager.repository.UserRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final DeskRepository deskRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final BookingLockService lockService;
    private final RabbitTemplate rabbitTemplate;

    @Transactional
    @CircuitBreaker(name = "bookingDatabase", fallbackMethod = "bookingFallback")
    @RateLimiter(name = "bookingCreation")
    @CacheEvict(value = "desksByFloor", allEntries = true) // Simple invalidation strategy
    public BookingResponse createBooking(BookingRequest request) {
        if (request.startTime().isAfter(request.endTime())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Start time must be before end time");
        }

        // 1. Distributed Lock Check
        if (!lockService.tryLock(request.deskId(), request.userId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Desk is currently being booked by another user (Locked)");
        }

        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        Desk desk = deskRepository.findById(request.deskId())
                .orElseThrow(() -> new EntityNotFoundException("Desk not found"));

        if (!desk.getIsActive()) {
             throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Desk is not active");
        }
        
        if (desk.getType() != null && !desk.getType().equalsIgnoreCase("DESK")) {
             throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This element (" + desk.getType() + ") cannot be booked");
        }
        
        if (desk.getFloor() != null && desk.getFloor().getOffice() != null) {
             Long deskCompanyId = desk.getFloor().getOffice().getCompany().getId();
             Long userCompanyId = user.getCompany() != null ? user.getCompany().getId() : null;

             if (!deskCompanyId.equals(userCompanyId)) {
                 throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only book desks in your company");
             }
        }

        // 2. Check Overlaps (DB Layer)
        List<Booking> overlapping = bookingRepository.findOverlappingBookings(
                request.deskId(), request.startTime(), request.endTime());

        if (!overlapping.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Desk is already booked for this time period");
        }

        Booking booking = Booking.builder()
                .user(user)
                .desk(desk)
                .startTime(request.startTime())
                .endTime(request.endTime())
                .status(Booking.BookingStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        Booking savedBooking = bookingRepository.save(booking);

        BookingResponse response = mapToResponse(savedBooking);
        
        // Broadcast LOCK event immediately for UI feedback (Optimistic)
        messagingTemplate.convertAndSend("/topic/bookings", response);
        
        return response;
    }
    
    // Fallback for Circuit Breaker
    public BookingResponse bookingFallback(BookingRequest request, Exception e) {
        // Log error
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Booking system is currently under heavy load. Please try again later.");
    }
    
    @Transactional
    public BookingResponse confirmBooking(Long bookingId, String userEmail) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found"));
        
        if (!booking.getUser().getEmail().equals(userEmail)) {
             throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your booking");
        }
        
        if (booking.getStatus() == Booking.BookingStatus.CONFIRMED) {
             return mapToResponse(booking);
        }
        
        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        Booking saved = bookingRepository.save(booking);
        
        // 3. Publish Event (EDA) instead of direct WebSocket
        // We use the default exchange for simplicity in this demo, routing key = queue name 'booking-notifications'
        // Ideally define specific exchange/queue
        BookingConfirmedEvent event = new BookingConfirmedEvent(
            saved.getId(), 
            saved.getUser().getId(), 
            saved.getDesk().getId(), 
            LocalDateTime.now()
        );
        rabbitTemplate.convertAndSend("booking-notifications", event); 
        
        return mapToResponse(saved);
    }

    private BookingResponse mapToResponse(Booking b) {
        return new BookingResponse(
                b.getId(), b.getUser().getId(), b.getDesk().getCode(), b.getStartTime(), b.getEndTime(), b.getStatus()
        );
    }

    public List<BookingResponse> getMyBookings(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        return bookingRepository.findByUserId(user.getId()).stream()
                .map(this::mapToResponse)
                .toList();
    }

    public void deleteBooking(Long bookingId, String userEmail) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found"));
        
        if (!booking.getUser().getEmail().equals(userEmail)) {
             throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only delete your own bookings");
        }
        
        Long deletedBookingId = booking.getId();
        bookingRepository.delete(booking);
        
        // Also release lock if exists (optional cleanup)
        lockService.unlock(booking.getDesk().getId());
        
        java.util.Map<String, Object> deletionEvent = java.util.Map.of("type", "DELETE", "bookingId", deletedBookingId);
        messagingTemplate.convertAndSend("/topic/bookings", (Object) deletionEvent);
    }
}



