package com.example.bustransport.utils;

import android.util.Patterns;

/**
 * Utility class for validating user inputs in forms.
 */
public class ValidationUtils {

    private ValidationUtils() {}

    /**
     * Returns true if the email is non-null, non-empty, and matches RFC email pattern.
     */
    public static boolean isValidEmail(String email) {
        return email != null
                && !email.trim().isEmpty()
                && Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches();
    }

    /**
     * Password must be at least 6 characters.
     */
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    /**
     * Full name must be at least 2 characters and contain only letters/spaces.
     */
    public static boolean isValidName(String name) {
        return name != null
                && name.trim().length() >= 2
                && name.trim().matches("[a-zA-Z ]+");
    }

    /**
     * Returns an error message string for the email field, or null if valid.
     */
    public static String emailError(String email) {
        if (email == null || email.trim().isEmpty()) return "Email is required";
        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) return "Enter a valid email";
        return null;
    }

    /**
     * Returns an error message string for the password field, or null if valid.
     */
    public static String passwordError(String password) {
        if (password == null || password.isEmpty()) return "Password is required";
        if (password.length() < 6) return "Password must be at least 6 characters";
        return null;
    }

    /**
     * Returns an error message for the name field, or null if valid.
     */
    public static String nameError(String name) {
        if (name == null || name.trim().isEmpty()) return "Full name is required";
        if (name.trim().length() < 2) return "Name is too short";
        if (!name.trim().matches("[a-zA-Z ]+")) return "Name may only contain letters";
        return null;
    }

    /**
     * Confirms passwords match.
     */
    public static boolean passwordsMatch(String pw1, String pw2) {
        return pw1 != null && pw1.equals(pw2);
    }
}
