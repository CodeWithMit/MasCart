package com.example.mascart.activities;

import android.app.UiAutomation;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.mascart.R;
import com.example.mascart.database.DBHelper;
import com.example.mascart.databinding.ActivitySignUpBinding;
import com.example.mascart.utils.Ui;
import com.example.mascart.utils.Validation;

public class SignUpActivity extends AppCompatActivity {
    private ActivitySignUpBinding binding;
    DBHelper dbHelper;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding=ActivitySignUpBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        dbHelper=DBHelper.getInstance(this);

        binding.btnSignUp.setOnClickListener(v -> {
            if (!validateForm()) {
                return;
            }

            registerUser();
        });
    }
    // Validate all fields
    private boolean validateForm() {

        return Validation.name(binding.etName)
                && Validation.email(binding.etRegisterEmail)
                && Validation.mobile(binding.etContact)
                && Validation.password(binding.etRegisterPassword)
                && Validation.confirmPassword(
                binding.etRegisterPassword,
                binding.etConfirmPassword
        );
    }
    private void registerUser() {

        String name = Validation.value(binding.etName);
        String email = Validation.value(binding.etRegisterEmail);
        String contact = Validation.value(binding.etContact);

        // Keep password unchanged
        String password = binding.etRegisterPassword
                .getText().toString();

        boolean hasError = false;
        if (dbHelper.isEmailExists(email)){
            binding.etRegisterEmail.setError("Email already exists");
            binding.etRegisterEmail.requestFocus();
            hasError = true;
        }
        if (dbHelper.isContactExist(contact)){
            binding.etContact.setError("Contact already exists");
            if (!hasError) {
                binding.etContact.requestFocus();
            }
            hasError = true;
        }

        if (hasError) {
            return;
        }

        boolean success = dbHelper.registerUser(name, email, contact, password);
        if (success) {
            Ui.toast(this, "Registration Successful");
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
        } else {
            Ui.toast(this, "Registration failed. Email or contact already exists.");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}