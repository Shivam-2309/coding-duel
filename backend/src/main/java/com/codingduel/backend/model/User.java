package com.codingduel.backend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "users")
public class User {

    // Kabhi nahi badalte
    @Id
    private final String id;
    @Indexed(unique = true)
    private final String email;
    private final Instant createdAt;

    // Baad mein badal sakte hain
    private String name;
    private String passwordHash;          // Google users ke liye null

    @Indexed(unique = true, sparse = true)
    private String googleId;              // password users ke liye null

    @Indexed(unique = true, sparse = true)
    private String codeforcesHandle;      // set hone tak null
    private boolean handleVerified;

    // Spring Data DB se padhte waqt yahi constructor use karega
    @PersistenceCreator
    private User(String id, String email, Instant createdAt, String name, String passwordHash,
                 String googleId, String codeforcesHandle, boolean handleVerified) {
        this.id = id;
        this.email = email;
        this.createdAt = createdAt;
        this.name = name;
        this.passwordHash = passwordHash;
        this.googleId = googleId;
        this.codeforcesHandle = codeforcesHandle;
        this.handleVerified = handleVerified;
    }

    // ---- Naya user banane ke do raaste ----

    public static User withPassword(String name, String email, String passwordHash) {
        // id null: save karte waqt Mongo khud ObjectId de dega
        return new User(null, email, Instant.now(), name, passwordHash, null, null, false);
    }

    public static User withGoogle(String name, String email, String googleId) {
        return new User(null, email, Instant.now(), name, null, googleId, null, false);
    }

    // ---- Meaningful methods (setters ki jagah) ----

    public void setCodeforcesHandle(String handle) {
        // Naya handle = phir se verify karna padega
        this.codeforcesHandle = handle;
        this.handleVerified = false;
    }

    public void markHandleVerified() {
        if (codeforcesHandle == null) {
            throw new IllegalStateException("Handle set kiye bina verify nahi ho sakta");
        }
        this.handleVerified = true;
    }

    public void linkGoogle(String googleId) {
        this.googleId = googleId;
    }

    // ---- Getters ----

    public String getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getName() {
        return name;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getGoogleId() {
        return googleId;
    }

    public String getCodeforcesHandle() {
        return codeforcesHandle;
    }

    public boolean isHandleVerified() {
        return handleVerified;
    }
}
