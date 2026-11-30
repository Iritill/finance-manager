package com.finance.core.exception;

public class FinanceException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public FinanceException(String message) {
        super(message);
    }
}
