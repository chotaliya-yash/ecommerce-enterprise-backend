package com.example.ecommerce.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Date;

@Getter
@Setter
@Entity
@Table(name = "refresh_tokens") // The actual table name in your database
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Stores the cryptographically random token string
    @Column(nullable = false, unique = true, length = 255)
    private String token;

    // Connects the token to a specific user identity string
    @Column(nullable = false, length = 100)
    private String username;

    // Forces exact timestamp checks down to the millisecond
    @Column(nullable = false, name = "expiry_date")
    private LocalDateTime expiryDate;

    // Tracks if a token has been explicitly invalidated/blacklisted
    @Column(nullable = false)
    private boolean revoked = false;

    public RefreshToken(String accessToken, String username, Date date, boolean revoked) {
    }

    public RefreshToken(String token, String username, LocalDateTime expiryDate, boolean revoked) {
        this.token = token;
        this.username = username;
        this.expiryDate = expiryDate;
        this.revoked = revoked;
    }
}

