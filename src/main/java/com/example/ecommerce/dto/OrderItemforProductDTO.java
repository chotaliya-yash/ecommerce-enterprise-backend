package com.example.ecommerce.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Setter
@Getter
public class OrderItemforProductDTO {
    private Long id;
    private String name;
    private Double price;
    private String category;
    private String brand;
    private Integer quantity;
}
