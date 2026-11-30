package com.finance.support;

import com.finance.core.security.PasswordHasher;

public class FakePasswordHasher implements PasswordHasher {

    @Override
    public String hash(String password) {
        return "hash:" + password;
    }

    @Override
    public boolean matches(String password, String stored) {
        return stored.equals("hash:" + password);
    }
}
