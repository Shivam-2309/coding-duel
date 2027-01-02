package com.codingduel.backend.exception;

/**
 * Login fail. GlobalExceptionHandler ise 401 banayega.
 *
 * Email galat ho ya password, message same hai, warna koi bhi pata laga sakta hai
 * ki kaunsi email registered hai.
 */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Invalid email or password");
    }
}
