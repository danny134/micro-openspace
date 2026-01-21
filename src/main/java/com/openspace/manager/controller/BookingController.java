package com.openspace.manager.controller;

import com.openspace.manager.dto.BookingRequest;
import com.openspace.manager.dto.BookingResponse;
import com.openspace.manager.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(@RequestBody BookingRequest request) {
        return new ResponseEntity<>(bookingService.createBooking(request), HttpStatus.CREATED);
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<BookingResponse> confirmBooking(@PathVariable Long id, java.security.Principal principal) {
        return ResponseEntity.ok(bookingService.confirmBooking(id, principal.getName()));
    }

    @GetMapping("/my")
    public ResponseEntity<?> getMyBookings(java.security.Principal principal) {
        return ResponseEntity.ok(bookingService.getMyBookings(principal.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBooking(@PathVariable Long id, java.security.Principal principal) {
        bookingService.deleteBooking(id, principal.getName());
        return ResponseEntity.noContent().build();
    }
}
