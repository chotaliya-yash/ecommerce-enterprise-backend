package com.example.ecommerce.dto;

import lombok.*;

@Data
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDTO {
    private Long id;
    private String name;
    private Double price;
    private String description;
    private Integer stock;
    private String color;
    private String size;
    private Boolean available;
    private String category;
    private String brand;
    private Long cartItem;
    private Integer quantity;
    private Integer reviews;
}
