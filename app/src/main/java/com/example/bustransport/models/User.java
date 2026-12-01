package com.example.bustransport.models;

/**
 * Model representing a registered user.
 * Passwords are stored as SHA-256 hashes — never plain text.
 */
public class User {

    private String email;
    private String fullName;
    private String passwordHash;  // SHA-256 hex digest
    private double cardBalance;

    public User(String email, String fullName, String passwordHash, double cardBalance) {
        this.email        = email;
        this.fullName     = fullName;
        this.passwordHash = passwordHash;
        this.cardBalance  = cardBalance;
    }

    public String getEmail()        { return email; }
    public String getFullName()     { return fullName; }
    public String getPasswordHash() { return passwordHash; }
    public double getCardBalance()  { return cardBalance; }

    public void setCardBalance(double cardBalance) { this.cardBalance = cardBalance; }

    public String getFormattedBalance() {
        return String.format("%.3f", cardBalance);
    }
}
