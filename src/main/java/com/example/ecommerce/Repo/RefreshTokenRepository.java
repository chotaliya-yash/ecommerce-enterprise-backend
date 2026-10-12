package com.example.ecommerce.Repo;

import com.example.ecommerce.model.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<Object> findByToken(String cookieTokenValue);
}