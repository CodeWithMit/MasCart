
package com.example.mascart.utils;

import android.content.Context;
import android.content.SharedPreferences;

public final class SessionManager {

    private static volatile SessionManager instance;

    private static final String PREF_NAME = "mascart_session";

    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_NAME = "name";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_CONTACT = "contact";
    private static final String KEY_LOGIN_TIME = "login_time";
    private static final String KEY_EXPIRY_TIME = "expiry_time";

    // Session duration: 7 days
    private static final long SESSION_DURATION =
            7L * 24 * 60 * 60 * 1000;

    private final SharedPreferences preferences;

    private SessionManager(Context context) {

        preferences = context.getApplicationContext()
                .getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );
    }

    // Singleton instance
    public static SessionManager getInstance(Context context) {

        if (instance == null) {

            synchronized (SessionManager.class) {

                if (instance == null) {
                    instance = new SessionManager(context);
                }
            }
        }

        return instance;
    }

    // Create session after successful login
    public void createSession(
            int userId,
            String name,
            String email,
            String contact
    ) {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }

        long currentTime = System.currentTimeMillis();

        preferences.edit()
                .putInt(KEY_USER_ID, userId)
                .putString(KEY_NAME, name)
                .putString(KEY_EMAIL, email)
                .putString(KEY_CONTACT, contact)
                .putLong(KEY_LOGIN_TIME, currentTime)
                .putLong(
                        KEY_EXPIRY_TIME,
                        currentTime + SESSION_DURATION
                )
                .apply();
    }
    public void upadateSession(String name,
                               String email,
                               String contact){


        preferences.edit()
                .putString(KEY_NAME, name)
                .putString(KEY_EMAIL, email)
                .putString(KEY_CONTACT, contact)
                .apply();

    }

    // Check whether session is valid
    public boolean isLoggedIn() {

        int userId = preferences.getInt(KEY_USER_ID, -1);

        long expiryTime = preferences.getLong(
                KEY_EXPIRY_TIME, 0
        );

        long loginTime = preferences.getLong(
                KEY_LOGIN_TIME, 0
        );

        long currentTime = System.currentTimeMillis();

        boolean valid = userId > 0
                && loginTime > 0
                && expiryTime > loginTime
                && currentTime >= loginTime
                && currentTime < expiryTime;

        if (!valid) {
            logout();
        }

        return valid;
    }

    // User ID
    public int getUserId() {
        return isLoggedIn()
                ? preferences.getInt(KEY_USER_ID, -1)
                : -1;
    }

    // User name
    public String getName() {
        return isLoggedIn()
                ? preferences.getString(KEY_NAME, "")
                : "";
    }

    // User email
    public String getEmail() {
        return isLoggedIn()
                ? preferences.getString(KEY_EMAIL, "")
                : "";
    }

    // User contact
    public String getContact() {
        return isLoggedIn()
                ? preferences.getString(KEY_CONTACT, "")
                : "";
    }

    // Remaining session time
    public long getRemainingSessionTime() {

        if (!isLoggedIn()) {
            return 0;
        }

        long expiryTime = preferences.getLong(
                KEY_EXPIRY_TIME, 0
        );

        return Math.max(
                0,
                expiryTime - System.currentTimeMillis()
        );
    }

    // Clear session during logout
    public void logout() {
        preferences.edit().clear().apply();
    }
}
