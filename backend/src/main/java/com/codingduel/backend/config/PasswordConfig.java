package com.codingduel.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordConfig {

    /**
     * Delegating encoder: naye passwords BCrypt se hash honge aur DB mein "{bcrypt}$2a$10$..."
     * jaise store honge. Prefix se pata rehta hai kaunsa algorithm laga tha, toh kal algorithm
     * badla (jaise Argon2) toh purane hashes bhi check ho jaayenge.
     *
     * Return type interface hai: AuthService ko sirf PasswordEncoder pata hai, BCrypt nahi.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
