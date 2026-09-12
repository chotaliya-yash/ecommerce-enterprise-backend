package com.example.ecommerce.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
public class CreateReviewRequestDTO {

    @NotNull(message = "Product ID is required")
    private Long productId;

    private Long userId;

    @Size(max = 2000, message = "Review cannot exceed 2000 characters")
    private String review;

    @NotNull(message = "Star rating is required")
    @Min(value = 1, message = "Rating must be at least 1 star")
    @Max(value = 5, message = "Rating cannot exceed 5 stars")
    private Integer starRating;
}
