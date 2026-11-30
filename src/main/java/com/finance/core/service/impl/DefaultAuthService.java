package com.finance.core.service.impl;

import com.finance.core.config.AppConfig;
import com.finance.core.dao.UserDao;
import com.finance.core.exception.AuthenticationException;
import com.finance.core.exception.ConflictException;
import com.finance.core.exception.ValidationException;
import com.finance.core.model.User;
import com.finance.core.security.PasswordHasher;
import com.finance.core.service.AuthService;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

public class DefaultAuthService implements AuthService {

    private static final Pattern LOGIN = Pattern.compile("^[a-z0-9_]{3,20}$");
    private static final int MAX_PASSWORD_LENGTH = 100;

    private final UserDao userDao;
    private final PasswordHasher hasher;
    private final AppConfig config;

    public DefaultAuthService(UserDao userDao, PasswordHasher hasher, AppConfig config) {
        this.userDao = Objects.requireNonNull(userDao);
        this.hasher = Objects.requireNonNull(hasher);
        this.config = Objects.requireNonNull(config);
    }

    @Override
    public User register(String login, String password) {
        String normalized = normalizeLogin(login);
        if (!LOGIN.matcher(normalized).matches()) {
            throw new ValidationException(
                    "Логин должен состоять из 3-20 символов: латинские буквы, цифры и подчёркивание.");
        }
        validatePassword(password);
        if (userDao.exists(normalized)) {
            throw new ConflictException("Пользователь \"" + normalized + "\" уже существует.");
        }
        User user = new User(normalized, hasher.hash(password));
        userDao.save(user);
        return user;
    }

    @Override
    public User authenticate(String login, String password) {
        String normalized = normalizeLogin(login);
        User user = userDao.findByLogin(normalized)
                .filter(found -> password != null && hasher.matches(password, found.passwordHash()))
                .orElseThrow(() -> new AuthenticationException("Неверный логин или пароль."));
        return user;
    }

    private void validatePassword(String password) {
        if (password == null || password.length() < config.minPasswordLength()) {
            throw new ValidationException("Пароль должен содержать не менее " + config.minPasswordLength()
                    + " символов.");
        }
        if (password.length() > MAX_PASSWORD_LENGTH) {
            throw new ValidationException("Пароль слишком длинный (максимум " + MAX_PASSWORD_LENGTH + ").");
        }
    }

    private String normalizeLogin(String login) {
        if (login == null || login.isBlank()) {
            throw new ValidationException("Логин не указан.");
        }
        return login.trim().toLowerCase(Locale.ROOT);
    }
}
