package com.me.habit.exception;

import lombok.RequiredArgsConstructor;

import java.util.Map;

public class SignUpValidationError extends RuntimeException {
    private final Map<String, String> errors;

    public SignUpValidationError(Map<String, String> errors){
        this.errors = errors;
    }

    public Map<String, String> getErrors() {
        return errors;
    }

}
