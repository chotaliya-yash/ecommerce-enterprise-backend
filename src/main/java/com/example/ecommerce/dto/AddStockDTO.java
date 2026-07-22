package com.example.ecommerce.dto;

import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AddStockDTO {
    private Integer quantityToAdd;
}
