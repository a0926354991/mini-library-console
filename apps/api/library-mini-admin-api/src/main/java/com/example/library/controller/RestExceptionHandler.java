package com.example.library.controller;

import com.example.library.exception.BusinessException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class RestExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(RestExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Object> handleBusinessException(BusinessException exception) {
        LOGGER.warn("Business error: {}", exception.getMessage(), exception);
        return ResponseEntity.badRequest().body(exception.toErrorResponseBody());
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Object> handleUnexpectedException(RuntimeException exception) {
        LOGGER.error("Unexpected system error.", exception);
        Map<String, Object> responseBody = new LinkedHashMap<>();
        responseBody.put("code", "B0000");
        responseBody.put("message", "系統忙碌中，請稍後再試。");
        responseBody.put("data", null);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(responseBody);
    }
}
