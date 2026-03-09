package com.example.library.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PostBooksRequestDTO {

    @NotBlank(message = "title is required")
    @Size(min = 1, max = 200, message = "title length must be between 1 and 200")
    private String title;

    @NotBlank(message = "author is required")
    @Size(min = 1, max = 120, message = "author length must be between 1 and 120")
    private String author;

    @NotNull(message = "totalQuantity is required")
    @Min(value = 1, message = "totalQuantity must be >= 1")
    @Max(value = 1_000_000, message = "totalQuantity is too large")
    private Integer totalQuantity;
}
