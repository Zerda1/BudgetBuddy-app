package com.budgetbuddy.common;

/**
 * Signals that a single request field is invalid for a reason that Bean
 * Validation annotations cannot express, for example a category that depends
 * on the transaction type. It is answered with HTTP 400 and a field error.
 */
public class FieldValidationException extends RuntimeException {

    private final String field;

    public FieldValidationException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
