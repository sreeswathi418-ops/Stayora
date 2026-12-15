package com.stayora.controller;

import com.stayora.dto.BookingRequest;
import com.stayora.dto.BookingResponse;
import com.stayora.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import com.stayora.entity.Booking;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.GrantedAuthority;
import io.jsonwebtoken.Claims;

@RestController
@CrossOrigin(origins = {
        "http://localhost:5173", "http://127.0.0.1:5173",
        "http://localhost:5174", "http://127.0.0.1:5174"})
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService bookingService;

    @GetMapping("/displaybookingsbyuserid/{userId}")
    public ResponseEntity<List<Booking>> displayBookingsByUserId(@PathVariable long userId,
            Authentication authentication) {
        boolean elevated = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_ADMIN") || role.equals("ROLE_HOST"));
        Claims claims = (Claims) authentication.getCredentials();
        Number tokenUserId = claims.get("userId", Number.class);
        if (!elevated && (tokenUserId == null || tokenUserId.longValue() != userId)) {
            throw new AccessDeniedException("You can only view your own bookings");
        }
        return ResponseEntity.ok(bookingService.displayBookingsByUserId(userId));
    }

    @PostMapping("/bookproperty")
    public ResponseEntity<BookingResponse> bookProperty(@RequestBody BookingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.bookProperty(request));
    }

    @DeleteMapping("/deletebooking")
    public ResponseEntity<String> deleteBooking(
            @RequestParam long userId,
            @RequestParam long propertyId,
            @RequestParam LocalDate checkIn,
            @RequestParam LocalDate checkOut) {
        return ResponseEntity.ok(bookingService.deleteBooking(userId, propertyId, checkIn, checkOut));
    }
}
