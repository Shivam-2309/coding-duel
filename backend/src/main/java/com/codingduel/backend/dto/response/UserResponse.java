package com.codingduel.backend.dto.response;

import java.time.Instant;

/**
 * API se bahar jaane wala user. passwordHash aur googleId jaan-boojh ke yahan nahi hain:
 * jo field is class mein nahi, woh kabhi galti se bhi JSON mein nahi ja sakti.
 */
public final class UserResponse {

    private final String id;
    private final String name;
    private final String email;
    private final String codeforcesHandle;
    private final boolean handleVerified;
    private final Instant createdAt;

    public UserResponse(String id, String name, String email, String codeforcesHandle,
                        boolean handleVerified, Instant createdAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.codeforcesHandle = codeforcesHandle;
        this.handleVerified = handleVerified;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getCodeforcesHandle() {
        return codeforcesHandle;
    }
    public boolean isHandleVerified() {
        return handleVerified;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
