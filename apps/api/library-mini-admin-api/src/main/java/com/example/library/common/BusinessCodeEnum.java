package com.example.library.common;

import lombok.Getter;

@Getter
public enum BusinessCodeEnum {

    SUCCESS("00000", "Success"),
    CLIENT_ERROR("A0000", "Client error"),
    OUT_OF_STOCK("A0001", "Book out of stock"),
    VALIDATION_ERROR("A0002", "Invalid request data"),
    INVALID_LOAN_STATE("A0003", "Loan not found or already returned"),
    SYSTEM_ERROR("B0000", "System internal error"),
    THIRD_PARTY_ERROR("C0000", "Third-party service error");

    private final String code;
    private final String message;

    BusinessCodeEnum(String code, String message) {
        this.code = code;
        this.message = message;
    }
}
