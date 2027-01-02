package com.codingduel.backend.config;

import com.codingduel.backend.security.PublicEndpoints;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

/**
 * Kaunsa endpoint khula hai aur kaunsa band. Ye rules controller se pehle chalte hain.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                // Rules upar se neeche check hote hain, pehla match jeet jaata hai
                .authorizeHttpRequests(auth -> auth
                        // Spring ka andar ka /error forward; band ho toh asli error 401 ban jaata hai
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(PublicEndpoints.matchers()).permitAll()
                        .anyRequest().authenticated())

                // JWT use karenge, toh server session nahi rakhega
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // CSRF tab chahiye jab browser login info khud bhejta ho (cookies).
                // 3.4 mein token cookie mein rakha toh ise dobara dekhna hai!
                .csrf(AbstractHttpConfigurer::disable)

                // Spring ke ready-made login nahi chahiye, apna /api/auth/login banega
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)

                // Login nahi hai toh 401 (iske bina Spring yahan 403 deta)
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .build();
    }
}
