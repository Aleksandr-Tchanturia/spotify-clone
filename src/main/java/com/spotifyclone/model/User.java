package com.spotifyclone.model;

import java.time.LocalDateTime;

/**
 * წარმოადგენს რეგისტრირებულ მომხმარებელს.
 * isPremium == true ნიშნავს რომ მომხმარებელს აქვს შეძენილი პრემიუმ პაკეტი
 * და არ ექვემდებარება საათში 4 skip-ის ლიმიტს.
 */
public class User {

    private int id;
    private String username;
    private String passwordHash;
    private String email;
    private boolean premium;
    private LocalDateTime premiumExpiresAt; // null თუ პრემიუმი არასდროს ყოფილა შეძენილი
    private LocalDateTime createdAt;

    public User() {
    }

    public User(int id, String username, String passwordHash, String email,
                boolean premium, LocalDateTime premiumExpiresAt, LocalDateTime createdAt) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.email = email;
        this.premium = premium;
        this.premiumExpiresAt = premiumExpiresAt;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isPremium() {
        return premium;
    }

    public void setPremium(boolean premium) {
        this.premium = premium;
    }

    public LocalDateTime getPremiumExpiresAt() {
        return premiumExpiresAt;
    }

    public void setPremiumExpiresAt(LocalDateTime premiumExpiresAt) {
        this.premiumExpiresAt = premiumExpiresAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return username;
    }
}
