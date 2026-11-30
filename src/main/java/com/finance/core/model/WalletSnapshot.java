package com.finance.core.model;

import java.util.List;

public record WalletSnapshot(
        String owner,
        List<CategorySnapshot> categories,
        List<TransactionSnapshot> transactions) {

    public WalletSnapshot {
        owner = owner == null ? "" : owner;
        categories = categories == null ? List.of() : List.copyOf(categories);
        transactions = transactions == null ? List.of() : List.copyOf(transactions);
    }

    public WalletSnapshot withOwner(String newOwner) {
        return new WalletSnapshot(newOwner, categories, transactions);
    }
}
