package com.example.library.common;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {

    private final BusinessCodeEnum businessCodeEnum;

    public BusinessException(BusinessCodeEnum businessCodeEnum) {
        super(businessCodeEnum.getMessage());
        this.businessCodeEnum = businessCodeEnum;
    }

    public BusinessException(BusinessCodeEnum businessCodeEnum, String message) {
        super(message);
        this.businessCodeEnum = businessCodeEnum;
    }
}
