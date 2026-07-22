package com.example.ecommerce.dto;

import lombok.*;

@Data
@Setter
@Getter
@ToString
@NoArgsConstructor    // Required by Jackson to create the empty object
@AllArgsConstructor   // Required if you instantiate it manually with all fields
public class ShippingAddressDTO {
    private String name;
    private String phone;
    private String email;
    private String address;
    private String city;
    private String state;
    private String paymentMethod;
    private Double shippingCost;
    private Double amount;
}
