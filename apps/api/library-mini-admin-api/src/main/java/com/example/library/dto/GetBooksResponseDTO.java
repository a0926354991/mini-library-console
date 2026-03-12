package com.example.library.dto;

public class GetBooksResponseDTO {

    private String code;
    private String message;
    private GetBooksDataDTO data;

    public GetBooksResponseDTO() {
    }

    public GetBooksResponseDTO(String code, String message, GetBooksDataDTO data) {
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

    public GetBooksDataDTO getData() {
        return data;
    }

    public void setData(GetBooksDataDTO data) {
        this.data = data;
    }
}
