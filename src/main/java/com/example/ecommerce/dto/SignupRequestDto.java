package com.example.ecommerce.dto;

import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Setter
@Getter
public class SignupRequestDto {
    private String username;
    private String password;
    private String name;
    private String email;
}
