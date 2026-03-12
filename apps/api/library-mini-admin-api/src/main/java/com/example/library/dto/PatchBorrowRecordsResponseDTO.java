package com.example.library.dto;

public class PatchBorrowRecordsResponseDTO {

    private String code;
    private String message;
    private PatchBorrowRecordsDataDTO data;

    public PatchBorrowRecordsResponseDTO() {
    }

    public PatchBorrowRecordsResponseDTO(String code, String message, PatchBorrowRecordsDataDTO data) {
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

    public PatchBorrowRecordsDataDTO getData() {
        return data;
    }

    public void setData(PatchBorrowRecordsDataDTO data) {
        this.data = data;
    }
}
