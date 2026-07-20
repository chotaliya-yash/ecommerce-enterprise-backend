package com.example.ecommerce.Security;

import com.example.ecommerce.Repo.UserRepository;
import com.example.ecommerce.dto.LoginRequestDto;
import com.example.ecommerce.dto.LoginResposeDto;
import com.example.ecommerce.dto.SignupRequestDto;
import com.example.ecommerce.dto.SignupResposeDto;
import com.example.ecommerce.model.User;
import com.example.ecommerce.model.type.Role;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private AuthUtil authUtil;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;


    @Transactional
    public LoginResposeDto login(LoginRequestDto loginRequestDto) {
        Authentication authentication =  authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequestDto.getUsername() , loginRequestDto.getPassword())
        );
        User user = ( User ) authentication.getPrincipal();
        String Token = authUtil.generateAccessToken(user);
        String Role = user.getRole().name();
        return new LoginResposeDto(Token , Role);
    }

    @Transactional
    public SignupResposeDto Signup(SignupRequestDto signupRequestDto) throws IllegalAccessException {
        User user = (User) userRepository.findByUsername(signupRequestDto.getUsername()).orElse(null);

        if(user != null) throw new IllegalAccessException("User already exists");

        user = userRepository.save(User.builder()
                        .username(signupRequestDto.getUsername())
                        .password(passwordEncoder.encode(signupRequestDto.getPassword()))
                        .role(Role.CUSTOMERS)
                        .email(signupRequestDto.getEmail())
                        .build());

        return new SignupResposeDto(user.getId(), user.getUsername());
    }

}
