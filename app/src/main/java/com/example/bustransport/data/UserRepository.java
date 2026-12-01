package com.example.bustransport.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.bustransport.models.User;
import com.example.bustransport.utils.HashUtils;

/**
 * Handles user account storage and retrieval via SharedPreferences.
 * Passwords are stored as SHA-256 hashes — never plain text.
 *
 * Storage format per user (prefix = "user_<email>_"):
 *   user_<email>_name     → full name
 *   user_<email>_hash     → SHA-256 password hash
 *   user_<email>_balance  → card balance as double string
 */
public class UserRepository {

    private static final String PREF_NAME    = "BusTransportUsers";
    private static final String KEY_NAME     = "_name";
    private static final String KEY_HASH     = "_hash";
    private static final String KEY_BALANCE  = "_balance";
    private static final String PREFIX       = "user_";

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    public UserRepository(Context context) {
        prefs  = context.getApplicationContext()
                        .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    /**
     * Registers a new user.
     *
     * @param email    User's email (used as unique key).
     * @param fullName Display name.
     * @param password Plain-text password (will be hashed before storage).
     * @return true if registration succeeded; false if email already exists.
     */
    public boolean registerUser(String email, String fullName, String password) {
        // Normalize email to lowercase for consistent keying
        String key = PREFIX + email.toLowerCase().trim();

        // Check for existing account
        if (prefs.contains(key + KEY_HASH)) {
            return false;  // Email already registered
        }

        // Hash password before saving
        String hash = HashUtils.sha256(password);
        if (hash == null) return false;

        editor.putString(key + KEY_NAME, fullName.trim());
        editor.putString(key + KEY_HASH, hash);
        editor.putFloat(key + KEY_BALANCE, 240.000f);  // Starting balance
        editor.apply();
        return true;
    }

    /**
     * Validates login credentials.
     *
     * @param email    The email entered by the user.
     * @param password The plain-text password entered by the user.
     * @return The matching User object, or null if credentials are wrong.
     */
    public User loginUser(String email, String password) {
        String key       = PREFIX + email.toLowerCase().trim();
        String storedHash = prefs.getString(key + KEY_HASH, null);

        if (storedHash == null) return null;  // No such user

        // Verify hashed password
        if (!HashUtils.verify(password, storedHash)) return null;

        String name    = prefs.getString(key + KEY_NAME, "");
        double balance = prefs.getFloat(key + KEY_BALANCE, 0f);

        return new User(email.toLowerCase().trim(), name, storedHash, balance);
    }

    /**
     * Retrieves a User by email (for displaying profile info).
     *
     * @return User object or null if not found.
     */
    public User getUserByEmail(String email) {
        if (email == null) return null;
        String key  = PREFIX + email.toLowerCase().trim();
        String hash = prefs.getString(key + KEY_HASH, null);
        if (hash == null) return null;

        String name    = prefs.getString(key + KEY_NAME, "");
        double balance = prefs.getFloat(key + KEY_BALANCE, 0f);
        return new User(email.toLowerCase().trim(), name, hash, balance);
    }

    /**
     * Updates the card balance for a user (e.g. after booking or top-up).
     */
    public void updateBalance(String email, double newBalance) {
        String key = PREFIX + email.toLowerCase().trim();
        editor.putFloat(key + KEY_BALANCE, (float) newBalance);
        editor.apply();
    }
}
