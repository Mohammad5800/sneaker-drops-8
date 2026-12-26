package com.pluralsight.sneakerdrops.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class ValidationExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(
            MethodArgumentNotValidException exception
    ) {

        List<Map<String, String>> errors = new ArrayList<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error -> {

                    Map<String, String> fieldError = new HashMap<>();

                    fieldError.put("field", error.getField());

                    fieldError.put(
                            "defaultMessage",
                            error.getDefaultMessage() == null
                                    ? "Invalid value"
                                    : error.getDefaultMessage()
                    );

                    errors.add(fieldError);
                });

        Map<String, Object> response = new HashMap<>();

        response.put("status", 400);
        response.put("errors", errors);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }
}