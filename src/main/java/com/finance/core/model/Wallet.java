package com.finance.core.model;

import com.finance.core.exception.ConflictException;
import com.finance.core.exception.NotFoundException;
import com.finance.core.exception.ValidationException;
import com.finance.core.util.Dates;
import com.finance.core.util.Money;
import com.finance.core.util.Names;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

public class Wallet {

    private final String owner;
    private final Map<String, Category> categories = new LinkedHashMap<>();
    private final List<Transaction> transactions = new ArrayList<>();

    public Wallet(String owner) {
        this.owner = Objects.requireNonNull(owner, "owner");
    }

    public String owner() {
        return owner;
    }

    public List<Category> categories() {
        return List.copyOf(categories.values());
    }

    public List<Transaction> transactions() {
        return List.copyOf(transactions);
    }

    public Optional<Category> findCategory(String name) {
        return Optional.ofNullable(categories.get(Names.key(name)));
    }

    public Category requireCategory(String name) {
        return findCategory(name).orElseThrow(() -> new NotFoundException(
                "Категория \"" + name + "\" не найдена. Добавьте её командой: category add \"" + name + "\"."));
    }

    public Category addCategory(String rawName) {
        String name = Names.normalize(rawName);
        String key = Names.key(name);
        if (categories.containsKey(key)) {
            throw new ConflictException("Категория \"" + name + "\" уже существует.");
        }
        Category category = new Category(name, null);
        categories.put(key, category);
        return category;
    }

    public Category renameCategory(String oldName, String rawNewName) {
        Category existing = requireCategory(oldName);
        String newName = Names.normalize(rawNewName);
        String oldKey = Names.key(existing.name());
        String newKey = Names.key(newName);
        if (!newKey.equals(oldKey) && categories.containsKey(newKey)) {
            throw new ConflictException("Категория \"" + newName + "\" уже существует.");
        }
        Category renamed = new Category(newName, existing.budget());
        Map<String, Category> rebuilt = new LinkedHashMap<>();
        categories.forEach((key, value) -> {
            if (key.equals(oldKey)) {
                rebuilt.put(newKey, renamed);
            } else {
                rebuilt.put(key, value);
            }
        });
        categories.clear();
        categories.putAll(rebuilt);
        transactions.replaceAll(t -> t.category().equals(existing.name()) ? t.withCategory(newName) : t);
        return renamed;
    }

    public Category removeCategory(String name) {
        Category existing = requireCategory(name);
        long used = transactions.stream().filter(t -> t.category().equals(existing.name())).count();
        if (used > 0) {
            throw new ConflictException("Нельзя удалить категорию \"" + existing.name()
                    + "\": с ней связано операций: " + used + ".");
        }
        categories.remove(Names.key(existing.name()));
        return existing;
    }

    public Category setBudget(String name, BigDecimal limit) {
        Category existing = requireCategory(name);
        Category updated = new Category(existing.name(), Money.requirePositive(limit));
        categories.put(Names.key(existing.name()), updated);
        return updated;
    }

    public Category clearBudget(String name) {
        Category existing = requireCategory(name);
        if (!existing.hasBudget()) {
            throw new ValidationException("Для категории \"" + existing.name() + "\" бюджет не задан.");
        }
        Category updated = new Category(existing.name(), null);
        categories.put(Names.key(existing.name()), updated);
        return updated;
    }

    public Transaction addTransaction(
            TransactionType type,
            String categoryName,
            BigDecimal amount,
            LocalDate date,
            String description) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(date, "date");
        Category category = requireCategory(categoryName);
        Transaction transaction = new Transaction(
                UUID.randomUUID(), type, category.name(), Money.requirePositive(amount), date,
                Names.description(description));
        transactions.add(transaction);
        return transaction;
    }

    public BigDecimal totalIncome() {
        return sum(transactions.stream().filter(t -> t.type() == TransactionType.INCOME));
    }

    public BigDecimal totalExpense() {
        return sum(transactions.stream().filter(t -> t.type() == TransactionType.EXPENSE));
    }

    public BigDecimal balance() {
        return totalIncome().subtract(totalExpense());
    }

    public BigDecimal expenseOf(String categoryName) {
        String name = requireCategory(categoryName).name();
        return sum(transactions.stream()
                .filter(t -> t.type() == TransactionType.EXPENSE && t.category().equals(name)));
    }

    public WalletSnapshot toSnapshot() {
        List<CategorySnapshot> categorySnapshots = categories.values().stream()
                .map(c -> new CategorySnapshot(c.name(), c.hasBudget() ? c.budget().toPlainString() : null))
                .toList();
        List<TransactionSnapshot> transactionSnapshots = transactions.stream()
                .map(t -> new TransactionSnapshot(t.id().toString(), t.type().name(), t.category(),
                        t.amount().toPlainString(), t.date().toString(), t.description()))
                .toList();
        return new WalletSnapshot(owner, categorySnapshots, transactionSnapshots);
    }

    public static Wallet fromSnapshot(WalletSnapshot snapshot) {
        Wallet wallet = new Wallet(snapshot.owner());
        for (CategorySnapshot item : snapshot.categories()) {
            Category added = wallet.addCategory(item.name());
            if (item.budget() != null && !item.budget().isBlank()) {
                wallet.setBudget(added.name(), Money.parse(item.budget()));
            }
        }
        for (TransactionSnapshot item : snapshot.transactions()) {
            Category category = wallet.requireCategory(item.category());
            wallet.transactions.add(new Transaction(
                    parseId(item.id()),
                    TransactionType.parse(item.type()),
                    category.name(),
                    Money.parse(item.amount()),
                    Dates.parse(item.date()),
                    Names.description(item.description())));
        }
        return wallet;
    }

    private static UUID parseId(String raw) {
        if (raw == null || raw.isBlank()) {
            return UUID.randomUUID();
        }
        try {
            return UUID.fromString(raw.trim());
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Некорректный идентификатор операции: " + raw);
        }
    }

    private static BigDecimal sum(Stream<Transaction> stream) {
        return stream.map(Transaction::amount).reduce(Money.zero(), BigDecimal::add);
    }
}
