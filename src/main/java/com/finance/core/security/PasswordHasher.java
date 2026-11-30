package com.finance.core.security;

public interface PasswordHasher {

    String hash(String password);

    boolean matches(String password, String stored);
}
