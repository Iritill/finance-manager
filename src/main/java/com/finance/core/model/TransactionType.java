package com.finance.core.model;

import com.finance.core.exception.ValidationException;
import java.util.Locale;

public enum TransactionType {
    INCOME,
    EXPENSE;

    public static TransactionType parse(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new ValidationException("Тип операции не указан.");
        }
        try {
            return valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Неизвестный тип операции \"" + raw + "\". Допустимо: INCOME, EXPENSE.");
        }
    }
}
