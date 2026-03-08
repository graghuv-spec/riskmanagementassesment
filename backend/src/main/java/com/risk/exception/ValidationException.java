package com.risk.exception;

public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }

    public static ValidationException invalidLoanAmount(String reason) {
        return new ValidationException("Invalid loan amount: " + reason);
    }

    public static ValidationException invalidInterestRate(String reason) {
        return new ValidationException("Invalid interest rate: " + reason);
    }

    public static ValidationException duplicateEntity(String message) {
        return new ValidationException("Entity already exists: " + message);
    }
}
