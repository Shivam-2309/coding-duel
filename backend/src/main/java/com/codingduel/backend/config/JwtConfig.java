package com.codingduel.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Configuration
public class JwtConfig {

    private static final int MIN_SECRET_BYTES = 32;

    // Yahi key token sign karegi aur verify bhi
    @Bean
    public SecretKey jwtSecretKey(@Value("${jwt.secret}") String base64Secret) {
        byte[] bytes = Base64.getDecoder().decode(base64Secret);
        // HS256 ko kam se kam 256 bit chahiye. Login pe fail hone se accha startup pe fail ho
        if (bytes.length < MIN_SECRET_BYTES) {
            throw new IllegalStateException("JWT_SECRET must be at least 32 bytes (base64 encoded)");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }
}
