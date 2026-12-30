package com.example.mascart.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.mascart.R;
import com.example.mascart.database.DBHelper;
import com.example.mascart.databinding.ActivityForgotBinding;
import com.example.mascart.utils.Ui;
import com.example.mascart.utils.Validation;

public class ForgotActivity extends AppCompatActivity {
    private ActivityForgotBinding binding;
    DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding=ActivityForgotBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        dbHelper=DBHelper.getInstance(this);
        binding.btnForgotPassword.setOnClickListener(v -> {
            if (!validateForm()) {
                return;
            }
            fogotPassword();
        });

    }

    private void fogotPassword() {
        String email=Validation.value(binding.etForgotPasswordEmail);
        String password=Validation.value(binding.etForgotPassword);

        if (!dbHelper.isEmailExists(email)){
            binding.etForgotPasswordEmail.setError("Email is not registered");
            binding.etForgotPasswordEmail.requestFocus();
            return;
        }

        boolean updated = dbHelper.updatePassword(email, password);
        if (updated) {
            Ui.toast(this, "Password updated successfully");
            finish();
        } else {
            Ui.toast(this, "Failed to update password");
        }
    }

    private boolean validateForm() {
        return  Validation.email(binding.etForgotPasswordEmail)
                && Validation.password(binding.etForgotPassword)
                && Validation.confirmPassword(
                binding.etForgotPassword,
                binding.etForgotPasswordConfirm);
    }

}