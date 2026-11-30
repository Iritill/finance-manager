package com.finance.core.service.impl;

import com.finance.core.dao.WalletDao;
import com.finance.core.model.Wallet;
import com.finance.core.service.WalletService;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class DefaultWalletService implements WalletService {

    private final WalletDao walletDao;
    private final Map<String, Wallet> opened = new HashMap<>();

    public DefaultWalletService(WalletDao walletDao) {
        this.walletDao = Objects.requireNonNull(walletDao);
    }

    @Override
    public Wallet open(String login) {
        Wallet existing = opened.get(login);
        if (existing != null) {
            return existing;
        }
        Wallet wallet = walletDao.findByOwner(login).orElseGet(() -> new Wallet(login));
        opened.put(login, wallet);
        return wallet;
    }

    @Override
    public Wallet get(String login) {
        Wallet wallet = opened.get(login);
        if (wallet == null) {
            throw new IllegalStateException("Кошелёк пользователя " + login + " не открыт");
        }
        return wallet;
    }

    @Override
    public void save(String login) {
        walletDao.save(get(login));
    }

    @Override
    public void close(String login) {
        Wallet wallet = opened.remove(login);
        if (wallet != null) {
            walletDao.save(wallet);
        }
    }

    @Override
    public void replace(String login, Wallet wallet) {
        get(login);
        opened.put(login, wallet);
        walletDao.save(wallet);
    }
}
