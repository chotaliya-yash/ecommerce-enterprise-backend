package com.example.ecommerce.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Data
@Setter
@Getter
@ToString
public class LoginRequestDto {
    private String username;
    private String password;
}
