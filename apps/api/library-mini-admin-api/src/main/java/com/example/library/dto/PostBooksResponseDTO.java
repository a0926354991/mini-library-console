package com.example.library.dto;

public class PostBooksResponseDTO {

    private String code;
    private String message;
    private PostBooksDataDTO data;

    public PostBooksResponseDTO() {
    }

    public PostBooksResponseDTO(String code, String message, PostBooksDataDTO data) {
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

    public PostBooksDataDTO getData() {
        return data;
    }

    public void setData(PostBooksDataDTO data) {
        this.data = data;
    }
}
