package com.stayora.exception;

import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<String> handleRequestFailure(ResponseStatusException exception) {
        return ResponseEntity.status(exception.getStatusCode()).body(exception.getReason());
    }

    @ExceptionHandler(ConcurrencyFailureException.class)
    public ResponseEntity<String> handleConcurrentBooking(ConcurrencyFailureException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body("Booking conflicted with another request. Please retry.");
    }
}
