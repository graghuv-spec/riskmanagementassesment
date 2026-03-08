package com.risk.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public static ResourceNotFoundException loanNotFound(Long loanId) {
        return new ResourceNotFoundException("Loan not found with id: " + loanId);
    }

    public static ResourceNotFoundException borrowerNotFound(Long borrowerId) {
        return new ResourceNotFoundException("Borrower not found with id: " + borrowerId);
    }

    public static ResourceNotFoundException riskScoreNotFound(Long riskId) {
        return new ResourceNotFoundException("Risk score not found with id: " + riskId);
    }

    public static ResourceNotFoundException institutionNotFound(Long institutionId) {
        return new ResourceNotFoundException("Institution not found with id: " + institutionId);
    }

    public static ResourceNotFoundException userNotFound(Long userId) {
        return new ResourceNotFoundException("User not found with id: " + userId);
    }
}
