package com.example.ecommerce.Controller;

import com.example.ecommerce.Security.AuthService;
import com.example.ecommerce.dto.LoginRequestDto;
import com.example.ecommerce.dto.LoginResposeDto;
import com.example.ecommerce.dto.SignupRequestDto;
import com.example.ecommerce.dto.SignupResposeDto;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/auth")
public class LoginAndSIgn {

    @Autowired
    AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDto loginRequestDto){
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
