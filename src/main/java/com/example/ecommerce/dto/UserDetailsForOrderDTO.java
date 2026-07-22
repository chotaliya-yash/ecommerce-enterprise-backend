package com.example.ecommerce.dto;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
@Builder
public class UserDetailsForOrderDTO {
    private String name;
    private String phone;
    private String email;
    private String address;
}
