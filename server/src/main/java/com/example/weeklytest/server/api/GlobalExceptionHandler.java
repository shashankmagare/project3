package com.example.weeklytest.server.api;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(ApiException.class)
  public ResponseEntity<ApiError> handleApiException(ApiException ex) {
    return ResponseEntity.status(ex.getStatus()).body(new ApiError(ex.getMessage()));
  }

  @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
  public ResponseEntity<ApiError> handleValidation(Exception ex) {
    String msg = "Invalid request";
    try {
      // Best-effort extraction (keeps this simple for the project).
      var methodEx = (MethodArgumentNotValidException) ex;
      msg = methodEx.getBindingResult().getFieldErrors().stream()
          .map(e -> e.getField() + ": " + e.getDefaultMessage())
          .collect(Collectors.joining(", "));
    } catch (Exception ignored) {
    }
    return ResponseEntity.badRequest().body(new ApiError(msg));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiError> handleOther(Exception ex) {
    // For a college project, avoid returning stack traces; return a short message.
    return ResponseEntity.internalServerError().body(new ApiError("Server error: " + ex.getMessage()));
  }
}

