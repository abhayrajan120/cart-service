package com.example.cart.exception;


import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.WebRequest;

import java.time.Instant;
import java.util.Map;

@ControllerAdvice
public class ApiExceptionHandler {

  @ExceptionHandler(NotFoundException.class)
  public ResponseEntity<Map<String,Object>> handleNotFound(NotFoundException ex, WebRequest req) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
      .body(Map.of("timestamp", Instant.now(), "error", ex.getMessage()));
  }

  @ExceptionHandler(ConflictException.class)
  public ResponseEntity<Map<String,Object>> handleConflict(ConflictException ex, WebRequest req) {
    return ResponseEntity.status(HttpStatus.CONFLICT)
      .body(Map.of("timestamp", Instant.now(), "error", ex.getMessage()));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<Map<String,Object>> handleGeneric(Exception ex, WebRequest req) {
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
      .body(Map.of("timestamp", Instant.now(), "error", "Unexpected error"));
  }
}
