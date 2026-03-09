package com.example.library.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {

    private String code;
    private String message;
    private T data;

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(BusinessCodeEnum.SUCCESS.getCode(), BusinessCodeEnum.SUCCESS.getMessage(), data);
    }

    public static <T> ApiResponse<T> error(BusinessCodeEnum businessCodeEnum) {
        return new ApiResponse<>(businessCodeEnum.getCode(), businessCodeEnum.getMessage(), null);
    }

    public static <T> ApiResponse<T> error(BusinessCodeEnum businessCodeEnum, String message) {
        return new ApiResponse<>(businessCodeEnum.getCode(), message, null);
    }
}
