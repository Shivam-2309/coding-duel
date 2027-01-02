package com.codingduel.backend.service;

import com.codingduel.backend.dto.request.LoginRequest;
import com.codingduel.backend.dto.request.SignupRequest;
import com.codingduel.backend.dto.response.UserResponse;
import com.codingduel.backend.exception.EmailAlreadyExistsException;
import com.codingduel.backend.exception.InvalidCredentialsException;
import com.codingduel.backend.mapper.UserMapper;
import com.codingduel.backend.model.User;
import com.codingduel.backend.repository.UserRepository;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       UserMapper userMapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
    }

    public UserResponse signup(SignupRequest request) {
        // 1. Normalize: "  Shivam@Gmail.COM " aur "shivam@gmail.com" ek hi user hain
        String email = normalizeEmail(request.getEmail());

        // 2. Sasta check pehle (~1ms, index se). Duplicate hai toh hash ka 100ms bachta hai
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException();
        }

        // 3. Mehenga kaam ab: BCrypt hash (plain password kahin store nahi hota)
        String passwordHash = passwordEncoder.encode(request.getPassword());

        // 4. User banao
        User user = User.withPassword(request.getName().trim(), email, passwordHash);

        // 5. Save. Race condition: do requests ek saath aayi aur dono ka exists-check false aaya,
        //    toh unique index doosri ko rokega -> DuplicateKeyException -> wahi 409
        User saved;
        try {
            saved = userRepository.save(user);
        } catch (DuplicateKeyException e) {
            throw new EmailAlreadyExistsException();
        }

        // 6. Bahar sirf DTO jaata hai, User model nahi
        return userMapper.toResponse(saved);
    }

    public UserResponse login(LoginRequest request) {
        String email = normalizeEmail(request.getEmail());

        User user = userRepository.findByEmail(email)
                .orElseThrow(InvalidCredentialsException::new);

        // Google user ka passwordHash null hota hai, wo password se login nahi kar sakta.
        // matches() hash ke andar se salt nikaal ke compare karta hai, equals() kaam nahi karega
        if (user.getPasswordHash() == null
                || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        return userMapper.toResponse(user);
    }

    // Signup aur login (3.4) dono yahi use karenge, warna case mismatch pe login fail hoga.
    // Locale.ROOT: Turkish jaise locale mein "I".toLowerCase() = "ı" ho jaata hai
    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
