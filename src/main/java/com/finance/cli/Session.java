package com.finance.cli;

import com.finance.core.exception.AuthenticationException;

public class Session {

    private String login;

    public boolean isActive() {
        return login != null;
    }

    public String login() {
        if (login == null) {
            throw new AuthenticationException(
                    "Сначала войдите: login <логин> <пароль> или зарегистрируйтесь: register <логин> <пароль>.");
        }
        return login;
    }

    public void start(String newLogin) {
        this.login = newLogin;
    }

    public void end() {
        this.login = null;
    }
}
