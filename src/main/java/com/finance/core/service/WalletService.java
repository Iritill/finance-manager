package com.finance.core.service;

import com.finance.core.model.Wallet;

public interface WalletService {

    Wallet open(String login);

    Wallet get(String login);

    void save(String login);

    void close(String login);

    void replace(String login, Wallet wallet);
}
