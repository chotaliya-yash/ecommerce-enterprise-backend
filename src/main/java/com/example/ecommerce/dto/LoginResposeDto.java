package com.example.ecommerce.dto;

import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class LoginResposeDto {
    String token;
    String role;

    public LoginResposeDto(String token, String role) {
        this.token = token;
        this.role = role;
    }
}
