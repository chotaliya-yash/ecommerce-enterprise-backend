package com.example.ecommerce.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@ToString
@Builder
public class OrderResponeDTO {
    private Long Id;
    private String name;
    private String phone;
    private String email;
    private String address;
    private String city;
    private String state;
    private String paymentMethod;
    private String paymentStatus;
    private String status;
    private Double shippingCost;
    private Double amount;
    private List<OrderItemforProductDTO> items;
    private LocalDateTime dateTime;
}
