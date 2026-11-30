package com.finance.core.model;

import java.util.List;

public record TransactionResult(Transaction transaction, List<Alert> alerts) {
}
