package com.example.ecommerce.dto;

import lombok.*;

@Data
@Setter
@Getter
@Builder
public class OrderDeliveryResponeDto {
    private Long id;
    private String name;
    private String address;
    private String phone;
    private Double amount;
    private String paymentStatus;
    private String paymentMethod;
    private String orderStatus;
}
