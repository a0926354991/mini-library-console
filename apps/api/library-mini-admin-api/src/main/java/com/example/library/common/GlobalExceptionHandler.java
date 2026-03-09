package com.example.library.common;

import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(BusinessException businessException) {
        LOGGER.warn("Business exception: code={}, message={}",
                businessException.getBusinessCodeEnum().getCode(),
                businessException.getMessage(),
                businessException);
        return ResponseEntity.ok(ApiResponse.error(businessException.getBusinessCodeEnum(), businessException.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException methodArgumentNotValidException) {
        List<String> validationErrors = methodArgumentNotValidException.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.toList());
        String message = String.join("; ", validationErrors);
        LOGGER.warn("Validation exception: {}", message, methodArgumentNotValidException);
        return ResponseEntity.ok(ApiResponse.error(BusinessCodeEnum.VALIDATION_ERROR, message));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleConstraintViolationException(
            ConstraintViolationException constraintViolationException) {
        LOGGER.warn("Constraint violation: {}", constraintViolationException.getMessage(), constraintViolationException);
        return ResponseEntity.ok(ApiResponse.error(BusinessCodeEnum.VALIDATION_ERROR,
                constraintViolationException.getMessage()));
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataAccessException(DataAccessException dataAccessException) {
        LOGGER.error("Data access exception", dataAccessException);
        return ResponseEntity.status(500).body(ApiResponse.error(BusinessCodeEnum.SYSTEM_ERROR));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponse<Void>> handleRuntimeException(RuntimeException runtimeException) {
        LOGGER.error("Unhandled runtime exception", runtimeException);
        return ResponseEntity.status(500).body(ApiResponse.error(BusinessCodeEnum.SYSTEM_ERROR));
    }
}
