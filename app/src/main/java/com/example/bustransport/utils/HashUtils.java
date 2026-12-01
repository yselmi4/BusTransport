package com.example.bustransport.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utility class for password hashing using SHA-256.
 * Never store plain-text passwords — always hash before saving.
 */
public class HashUtils {

    private HashUtils() {}  // Static utility; prevent instantiation

    /**
     * Hashes a plain-text password using SHA-256 and returns the hex string.
     *
     * @param password The plain-text password to hash.
     * @return A 64-character hex string, or null on failure.
     */
    public static String sha256(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(password.getBytes("UTF-8"));
            // Convert byte array to hex string
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException | java.io.UnsupportedEncodingException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Verifies a plain-text password against a stored SHA-256 hash.
     *
     * @param password   Plain-text candidate password.
     * @param storedHash The hash retrieved from storage.
     * @return true if the password matches the stored hash.
     */
    public static boolean verify(String password, String storedHash) {
        if (password == null || storedHash == null) return false;
        String hash = sha256(password);
        return storedHash.equals(hash);
    }
}
