package com.example.ecommerce.Controller;

import com.example.ecommerce.Security.AuthService;
import com.example.ecommerce.dto.LoginRequestDto;
import com.example.ecommerce.dto.LoginResposeDto;
import com.example.ecommerce.dto.SignupRequestDto;
import com.example.ecommerce.dto.SignupResposeDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class UserController {

    @Autowired
    AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResposeDto> login(@RequestBody LoginRequestDto loginRequestDto){
        System.out.println(loginRequestDto);
        return ResponseEntity.ok(authService.login(loginRequestDto));
    }

    @PostMapping("/signup")
    public ResponseEntity<SignupResposeDto> signup(@RequestBody SignupRequestDto signupRequestDto){
        try {
            System.out.println(signupRequestDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(authService.Signup(signupRequestDto));
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }
}
