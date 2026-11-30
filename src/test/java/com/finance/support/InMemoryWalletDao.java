package com.finance.support;

import com.finance.core.dao.WalletDao;
import com.finance.core.model.Wallet;
import com.finance.core.model.WalletSnapshot;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryWalletDao implements WalletDao {

    private final Map<String, WalletSnapshot> stored = new HashMap<>();
    private int saves;

    @Override
    public Optional<Wallet> findByOwner(String login) {
        return Optional.ofNullable(stored.get(login)).map(Wallet::fromSnapshot);
    }

    @Override
    public void save(Wallet wallet) {
        stored.put(wallet.owner(), wallet.toSnapshot());
        saves++;
    }

    public int saves() {
        return saves;
    }
}
