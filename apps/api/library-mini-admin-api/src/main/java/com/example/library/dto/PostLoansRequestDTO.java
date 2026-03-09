package com.example.library.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PostLoansRequestDTO {

    @NotNull(message = "bookId is required")
    @Min(value = 1, message = "bookId must be >= 1")
    private Long bookId;

    @NotBlank(message = "borrowerName is required")
    @Size(min = 1, max = 60, message = "borrowerName length must be between 1 and 60")
    private String borrowerName;
}
