package com.example.ecommerce.dto;

import lombok.*;

@Data
@Setter
@Getter
@Builder
public class UserDTO {
    private Long id ;
    private String username;
    private String password;
    private String email;
    private String phone;
    private String address;
    private String role;
}
