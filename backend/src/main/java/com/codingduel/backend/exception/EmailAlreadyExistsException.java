package com.codingduel.backend.exception;

/**
 * Signup pe email pehle se registered ho. GlobalExceptionHandler ise 409 Conflict banayega.
 *
 * Message mein email jaan-boojh ke nahi hai: ye message logs mein bhi jaa sakta hai,
 * aur email personal data hai.
 */
public class EmailAlreadyExistsException extends RuntimeException {

    public EmailAlreadyExistsException() {
        super("Email is already registered");
    }
}
