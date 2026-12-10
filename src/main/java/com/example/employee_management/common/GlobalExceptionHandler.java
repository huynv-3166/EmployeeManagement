package com.example.employee_management.common;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final MessageSource messageSource;

    public GlobalExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, String>> handleBusiness(
            BusinessException exception,
            Locale locale) {

        ErrorCode errorCode = exception.getErrorCode();

        HttpStatus status = switch (errorCode) {
            case EMPLOYEE_NOT_FOUND, DEPARTMENT_NOT_FOUND ->
                HttpStatus.NOT_FOUND;
            case USERNAME_ALREADY_EXISTS ->
                HttpStatus.CONFLICT;
            case PASSWORD_TOO_LONG ->
                HttpStatus.BAD_REQUEST;
        };

        String message = messageSource.getMessage(
                errorCode.getMessageKey(),
                null,
                locale);

        return ResponseEntity.status(status)
                .body(Map.of("error", message));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(
            MethodArgumentNotValidException exception) {

        Map<String, String> errors = new LinkedHashMap<>();

        for (FieldError error : exception.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }

        return ResponseEntity.badRequest().body(errors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleMalformedJson(
            HttpMessageNotReadableException exception,
            Locale locale) {

        String message = messageSource.getMessage(
                "error.request.malformed-json",
                null,
                locale);

        return ResponseEntity.badRequest()
                .body(Map.of("error", message));
    }
}
