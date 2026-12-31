package com.codingduel.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.Map;

/**
 * Har error ka ek hi JSON shape, taaki frontend ko hamesha pata ho kya aayega.
 * fieldErrors sirf validation errors mein bharta hai; null ho toh JSON mein dikhta hi nahi.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class ErrorResponse {

    private final int status;                       // 409
    private final String error;                     // "Conflict"
    private final String message;                   // "Email is already registered"
    private final Instant timestamp;
    private final Map<String, String> fieldErrors;  // { "email": "Email must be valid" }

    private ErrorResponse(HttpStatus httpStatus, String message, Map<String, String> fieldErrors) {
        this.status = httpStatus.value();
        this.error = httpStatus.getReasonPhrase();
        this.message = message;
        this.timestamp = Instant.now();
        // Defensive copy: bahar wala apna map badle toh bhi humari copy na badle,
        // aur copy unmodifiable hai. copyOf(null) exception deta hai, isliye null check.
        this.fieldErrors = fieldErrors == null ? null : Map.copyOf(fieldErrors);
    }

    // Normal error: 409, 404, 401...
    public static ErrorResponse of(HttpStatus status, String message) {
        return new ErrorResponse(status, message, null);
    }

    // Validation error: 400 + har galat field ka message
    public static ErrorResponse withFieldErrors(HttpStatus status, String message,
                                                Map<String, String> fieldErrors) {
        return new ErrorResponse(status, message, fieldErrors);
    }

    public int getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    public String getMessage() {
        return message;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}
