package com.finance.core.service;

import com.finance.core.model.TransactionResult;
import com.finance.core.model.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;

public interface TransactionService {

    TransactionResult add(
            String login,
            TransactionType type,
            String category,
            BigDecimal amount,
            LocalDate date,
            String description);
}
