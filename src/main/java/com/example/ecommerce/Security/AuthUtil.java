package com.example.ecommerce.Security;

import com.example.ecommerce.Repo.RefreshTokenRepository;
import com.example.ecommerce.model.RefreshToken;
import com.example.ecommerce.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Date;

@Component
public class AuthUtil {

    @Value("${jwt.secretKey}")
    private String jwtSecretKey;
    private final RefreshTokenRepository refreshTokenRepository;

    public AuthUtil(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    private SecretKey getSecretKey(){
        return Keys.hmacShaKeyFor(jwtSecretKey.getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(User user){
        return Jwts.builder()
                .subject(user.getUsername())
                .claim("userId", user.getUsername())
                .issuedAt(new Date())
                .signWith(getSecretKey())
                .expiration(new Date(System.currentTimeMillis() + 1000*60*15))
                .compact();
    }

    public String getUsernameFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(getSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claims.getSubject();
    }

    public String verifyDbRefreshTokenAndGetUsername(String cookieTokenValue) {
        RefreshToken dbToken = (RefreshToken) refreshTokenRepository.findByToken(cookieTokenValue)
                .orElseThrow(() -> new RuntimeException("Authentication Session Error: Token not found in database."));

        // 2. Security Check: Has the token been flagged as blacklisted or revoked?
        if (dbToken.isRevoked()) {
            throw new RuntimeException("Security Violation: This token has been blacklisted.");
        }

        // 3. Expiration Check: Compare DB timestamp against the current server time
        if (dbToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            refreshTokenRepository.delete(dbToken); // Clean up the expired row to save DB storage space
            throw new RuntimeException("Session Expired: Please log back in.");
        }

        // If all database validations clear, return the user identity to map a new JWT Cookie
        return dbToken.getUsername();
    }
}
