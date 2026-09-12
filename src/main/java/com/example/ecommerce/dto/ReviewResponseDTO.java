package com.example.ecommerce.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class ReviewResponseDTO {
    private Long id;
    private Long productId;
    private String productName;
    private Long userId;
    private String username;
    private String review;
    private Integer starRating;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
