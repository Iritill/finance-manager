package com.finance.core.model;

public record TransactionSnapshot(
        String id,
        String type,
        String category,
        String amount,
        String date,
        String description) {
}
