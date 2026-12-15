package com.stayora.security;

public class AuthenticatedUser {
    private final long userId;
    private final String email;

    public AuthenticatedUser(long userId, String email) {
        this.userId = userId;
        this.email = email;
    }

    public long getUserId() {
        throw new UnsupportedOperationException("Not implemented yet");
    }
    public String getEmail() {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}

