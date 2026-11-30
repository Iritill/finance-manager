package com.finance.core.exception;

public class ValidationException extends FinanceException {
    private static final long serialVersionUID = 1L;

    public ValidationException(String message) {
        super(message);
    }
}
