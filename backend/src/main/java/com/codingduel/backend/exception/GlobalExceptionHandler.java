package com.codingduel.backend.exception;

import com.codingduel.backend.dto.response.ErrorResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Exceptions ko HTTP response mein badalta hai. Har error ka body ErrorResponse hota hai.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleEmailAlreadyExists(EmailAlreadyExistsException ex) {
        HttpStatus status = HttpStatus.CONFLICT;
        return ResponseEntity.status(status).body(ErrorResponse.of(status, ex.getMessage()));
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleInvalidCredentials(InvalidCredentialsException ex) {
        HttpStatus status = HttpStatus.UNAUTHORIZED;
        return ResponseEntity.status(status).body(ErrorResponse.of(status, ex.getMessage()));
    }

    // @Valid fail: har galat field ka message "fieldErrors" mein jaata hai
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers,
            HttpStatusCode statusCode, WebRequest request) {

        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            // Ek field pe do errors hon toh pehla rakho
            fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }

        HttpStatus status = HttpStatus.valueOf(statusCode.value());
        ErrorResponse body = ErrorResponse.withFieldErrors(status, "Validation failed", fieldErrors);
        return super.handleExceptionInternal(ex, body, headers, statusCode, request);
    }

    // Spring ki apni errors (galat JSON, 405...) yahan se guzarti hain. Spring unka body
    // ProblemDetail banata hai, hum use ErrorResponse mein badalte hain taaki format ek rahe.
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, Object body, HttpHeaders headers,
            HttpStatusCode statusCode, WebRequest request) {

        HttpStatus status = HttpStatus.valueOf(statusCode.value());
        ProblemDetail problem = null;
        if (body instanceof ProblemDetail detail) {
            problem = detail;
        } else if (ex instanceof org.springframework.web.ErrorResponse springError) {
            problem = springError.getBody();
        }

        String message = problem != null && problem.getDetail() != null
                ? problem.getDetail()
                : status.getReasonPhrase();
        return super.handleExceptionInternal(
                ex, ErrorResponse.of(status, message), headers, statusCode, request);
    }
}
