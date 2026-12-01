package com.example.bustransport.data;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Manages the current user session using SharedPreferences.
 * Handles login state, active user email, and logout.
 */
public class SessionManager {

    private static final String PREF_NAME     = "BusTransportSession";
    private static final String KEY_IS_LOGGED  = "isLoggedIn";
    private static final String KEY_USER_EMAIL = "userEmail";
    private static final String KEY_USER_NAME  = "userName";
    private static final String KEY_BALANCE    = "cardBalance";

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        // Use application context to avoid memory leaks
        prefs  = context.getApplicationContext()
                        .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    /**
     * Saves the user session after successful login.
     *
     * @param email    Logged-in user's email.
     * @param fullName Logged-in user's display name.
     * @param balance  Logged-in user's current balance.
     */
    public void createLoginSession(String email, String fullName, float balance) {
        editor.putBoolean(KEY_IS_LOGGED, true);
        editor.putString(KEY_USER_EMAIL, email);
        editor.putString(KEY_USER_NAME, fullName);
        editor.putFloat(KEY_BALANCE, balance);
        editor.apply();
    }

    /** @return true if a session exists (user is logged in). */
    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED, false);
    }

    /** @return The currently logged-in user's email, or null. */
    public String getUserEmail() {
        return prefs.getString(KEY_USER_EMAIL, null);
    }

    /** @return The currently logged-in user's display name, or null. */
    public String getUserName() {
        return prefs.getString(KEY_USER_NAME, null);
    }

    public float getCardBalance() {
        return prefs.getFloat(KEY_BALANCE, 0.0f);
    }

    public void updateBalance(float newBalance) {
        editor.putFloat(KEY_BALANCE, newBalance);
        editor.apply();
    }

    /**
     * Clears the session — used during logout.
     * Removes all session keys so isLoggedIn() returns false.
     */
    public void logout() {
        editor.remove(KEY_IS_LOGGED);
        editor.remove(KEY_USER_EMAIL);
        editor.remove(KEY_USER_NAME);
        editor.apply();
    }
}
