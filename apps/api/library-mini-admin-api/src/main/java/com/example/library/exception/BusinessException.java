package com.example.library.exception;

import java.util.LinkedHashMap;
import java.util.Map;

public class BusinessException extends RuntimeException {

    private final String code;

    public BusinessException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public Map<String, Object> toErrorResponseBody() {
        Map<String, Object> responseBody = new LinkedHashMap<>();
        responseBody.put("code", code);
        responseBody.put("message", getMessage());
        responseBody.put("data", null);
        return responseBody;
    }
}
