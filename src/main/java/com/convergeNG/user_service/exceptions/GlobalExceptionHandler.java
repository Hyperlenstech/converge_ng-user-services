package com.convergeNG.user_service.exceptions;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import com.convergeNG.user_service.dto.ResponseDTO.GenericResponse;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<GenericResponse<Object>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
            errors.put(error.getField(), error.getDefaultMessage())
        );

        GenericResponse<Object> response = GenericResponse.<Object>builder()
                .success(false)
                .message("Validation failed")
                .data(errors)
                .timestamp(Instant.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .build();

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<GenericResponse<Object>> handleResourceNotFoundException(ResourceNotFoundException ex) {
        GenericResponse<Object> response = GenericResponse.<Object>builder()
                .success(false)
                .message(ex.getMessage())
                .timestamp(Instant.now())
                .status(HttpStatus.NOT_FOUND.value())
                .build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<GenericResponse<Object>> handleUserAlreadyExistsException(UserAlreadyExistsException ex) {
        GenericResponse<Object> response = GenericResponse.<Object>builder()
                .success(false)
                .message(ex.getMessage())
                .timestamp(Instant.now())
                .status(HttpStatus.CONFLICT.value())
                .build();
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

     @ExceptionHandler(ValidationException.class)
    public ResponseEntity<GenericResponse<Object>> handleValidationException(ValidationException ex) {
        Map<String, Object> details = new HashMap<>();
        details.put("validationType", ex.getValidationType());
        details.put("field", ex.getField());

        GenericResponse<Object> response = GenericResponse.<Object>builder()
                .success(false)
                .message(ex.getMessage())
                .data(details)
                .timestamp(Instant.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(ThirdPartyApiException.class)
    public ResponseEntity<GenericResponse<Object>> handleThirdPartyApiException(ThirdPartyApiException ex) {
        Map<String, Object> details = new HashMap<>();
        details.put("serviceName", ex.getServiceName());
        details.put("statusCode", ex.getStatusCode());

        GenericResponse<Object> response = GenericResponse.<Object>builder()
                .success(false)
                .message(ex.getMessage())
                .data(details)
                .timestamp(Instant.now())
                .status(HttpStatus.SERVICE_UNAVAILABLE.value())
                .build();

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<GenericResponse<Object>> handleRuntimeException(RuntimeException ex) {
        GenericResponse<Object> response = GenericResponse.<Object>builder()
                .success(false)
                .message(ex.getMessage() != null ? ex.getMessage() : "Internal server error")
                .timestamp(Instant.now())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
