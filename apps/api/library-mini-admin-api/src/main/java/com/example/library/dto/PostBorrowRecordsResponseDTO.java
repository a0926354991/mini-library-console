package com.example.library.dto;

public class PostBorrowRecordsResponseDTO {

    private String code;
    private String message;
    private PostBorrowRecordsDataDTO data;

    public PostBorrowRecordsResponseDTO() {
    }

    public PostBorrowRecordsResponseDTO(String code, String message, PostBorrowRecordsDataDTO data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public PostBorrowRecordsDataDTO getData() {
        return data;
    }

    public void setData(PostBorrowRecordsDataDTO data) {
        this.data = data;
    }
}
