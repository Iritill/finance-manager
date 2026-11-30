package com.finance.core.service.impl;

import com.finance.core.model.Category;
import com.finance.core.model.Wallet;
import com.finance.core.service.CategoryService;
import com.finance.core.service.WalletService;
import java.util.List;
import java.util.Objects;

public class DefaultCategoryService implements CategoryService {

    private final WalletService walletService;

    public DefaultCategoryService(WalletService walletService) {
        this.walletService = Objects.requireNonNull(walletService);
    }

    @Override
    public Category add(String login, String name) {
        Category category = walletService.get(login).addCategory(name);
        walletService.save(login);
        return category;
    }

    @Override
    public Category rename(String login, String oldName, String newName) {
        Category category = walletService.get(login).renameCategory(oldName, newName);
        walletService.save(login);
        return category;
    }

    @Override
    public Category remove(String login, String name) {
        Category category = walletService.get(login).removeCategory(name);
        walletService.save(login);
        return category;
    }

    @Override
    public List<Category> list(String login) {
        Wallet wallet = walletService.get(login);
        return wallet.categories();
    }
}
