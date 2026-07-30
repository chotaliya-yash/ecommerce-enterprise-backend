package com.example.ecommerce.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MonthAndAmount {
    private String month;
    private Double amount;
    private Double different;

    public MonthAndAmount(String month, Double amount) {
        this.month = month;
        this.amount = amount;
    }
}
