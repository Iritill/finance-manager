package com.finance.core.service;

import com.finance.core.model.Alert;
import com.finance.core.model.Wallet;
import java.util.List;

public interface AlertService {

    List<Alert> evaluateCategory(Wallet wallet, String category);

    List<Alert> evaluateBalance(Wallet wallet);
}
