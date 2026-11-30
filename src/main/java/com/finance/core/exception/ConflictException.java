package com.finance.core.exception;

public class ConflictException extends FinanceException {
    private static final long serialVersionUID = 1L;

    public ConflictException(String message) {
        super(message);
    }
}
