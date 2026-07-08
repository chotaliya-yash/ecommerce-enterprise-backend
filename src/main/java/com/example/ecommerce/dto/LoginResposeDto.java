package com.example.ecommerce.dto;

import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class LoginResposeDto {
    String token;
    Long id;

    public LoginResposeDto(String token, Long id) {
        this.token = token;
        this.id = id;
    }
}
