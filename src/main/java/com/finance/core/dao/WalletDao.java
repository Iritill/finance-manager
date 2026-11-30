package com.finance.core.dao;

import com.finance.core.model.Wallet;
import java.util.Optional;

public interface WalletDao {

    Optional<Wallet> findByOwner(String login);

    void save(Wallet wallet);
}
