
package com.example.mascart.utils;

import android.util.Patterns;
import android.widget.EditText;

public final class Validation {

    private Validation() {
        // Prevent object creation
    }

    // Get trimmed input
    public static String value(EditText editText) {
        return editText.getText().toString().trim();
    }

    // Required field
    public static boolean required(EditText editText, String message) {

        if (value(editText).isEmpty()) {
            return showError(editText, message);
        }

        editText.setError(null);
        return true;
    }

    // Name validation
    public static boolean name(EditText editText) {

        String name = value(editText);

        if (name.isEmpty()) {
            return showError(editText, "Please enter your name");
        }

        if (name.length() < 3 || name.length() > 50) {
            return showError(editText, "Name must be 3-50 characters");
        }

        if (!name.matches("^[\\p{L}][\\p{L} .'-]*$")) {
            return showError(editText, "Please enter a valid name");
        }

        editText.setError(null);
        return true;
    }

    // Email validation
    public static boolean email(EditText editText) {

        String email = value(editText);

        if (email.isEmpty()) {
            return showError(editText, "Please enter your email");
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return showError(editText, "Please enter a valid email");
        }

        editText.setError(null);
        return true;
    }

    // Indian mobile number validation
    public static boolean mobile(EditText editText) {

        String mobile = value(editText);

        if (mobile.isEmpty()) {
            return showError(editText, "Please enter your contact number");
        }

        if (!mobile.matches("^[6-9][0-9]{9}$")) {
            return showError(editText, "Please enter a valid 10-digit mobile number");
        }

        editText.setError(null);
        return true;
    }

    // Password validation
    public static boolean password(EditText editText) {

        String password = editText.getText().toString();

        if (password.isEmpty()) {
            return showError(editText, "Please enter your password");
        }

        if (password.length() < 4) {
            return showError(editText, "Password must be at least 4 characters");
        }

        editText.setError(null);
        return true;
    }

    // Confirm password validation
    public static boolean confirmPassword(
            EditText password,
            EditText confirmPassword) {

        String pass = password.getText().toString();
        String confirm = confirmPassword.getText().toString();

        if (confirm.isEmpty()) {
            return showError(
                    confirmPassword,
                    "Please confirm your password"
            );
        }

        if (!pass.equals(confirm)) {
            return showError(
                    confirmPassword,
                    "Password does not match"
            );
        }

        confirmPassword.setError(null);
        return true;
    }

    // Common error method
    private static boolean showError(EditText editText, String message) {

        editText.setError(message);
        editText.requestFocus();

        return false;
    }

    // Clear error
    public static void clearError(EditText editText) {
        editText.setError(null);
    }
}
