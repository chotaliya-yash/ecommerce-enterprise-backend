package com.example.ecommerce.Service;

import com.example.ecommerce.Repo.RefreshTokenRepository;
import com.example.ecommerce.model.RefreshToken;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RefreshTokenService {

    @Autowired
    public RefreshTokenRepository refreshTokenRepository;

    public RefreshToken TokenStore(RefreshToken refreshToken){
        return refreshTokenRepository.save(refreshToken);
    }

}
