package com.finance.core.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record Transaction(
        UUID id,
        TransactionType type,
        String category,
        BigDecimal amount,
        LocalDate date,
        String description) {

    public Transaction withCategory(String newCategory) {
        return new Transaction(id, type, newCategory, amount, date, description);
    }
}
