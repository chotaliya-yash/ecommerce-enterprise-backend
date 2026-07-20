package com.example.ecommerce.dto;

import lombok.*;

@Data
@Getter
@Setter
@Builder
public class EmployeeResponeDTO {
    private Long id;

    private String username;

    private String password;

    private String email;

    private String phone;

    private String address;

    private String role;

    private String position;
}
