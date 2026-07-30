package com.example.ecommerce.dto;

import com.example.ecommerce.model.type.ExpenseCategory;
import com.example.ecommerce.model.type.PaymentMethod;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RequestExpenseDTO {
    private Long id;
    private String title;
    private Double amount;
    private ExpenseCategory category;
    private PaymentMethod paymentMethod;

    private LocalDateTime expenseDate;
    private String description;
    private String recordedBy;
}
