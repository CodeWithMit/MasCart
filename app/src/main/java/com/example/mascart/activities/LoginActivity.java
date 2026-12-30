package com.example.mascart.activities;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.mascart.R;
import com.example.mascart.database.DBHelper;
import com.example.mascart.databinding.ActivityLoginBinding;
import com.example.mascart.utils.SessionManager;
import com.example.mascart.utils.Ui;
import com.example.mascart.utils.Validation;

public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;
    private SessionManager sessionManager;
    private DBHelper dbHelper;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding=ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        dbHelper = DBHelper.getInstance(this);
        binding.btnLogin.setOnClickListener(v -> {

            if (!validateForm()) {
                return;
            }

            loginUser();
        });
        binding.tvGoToSignUp.setOnClickListener(v -> startActivity(new Intent(this, SignUpActivity.class)));
        binding.tvForgotPassword.setOnClickListener(v->startActivity(new Intent(this,ForgotActivity.class)));


    }
    private void loginUser() {
        String email = Validation.value(binding.etLoginEmail);

        String password = binding.etLoginPassword
                .getText().toString();
        sessionManager=SessionManager.getInstance(this);
        try (Cursor cursor=dbHelper.getUserByLogin(email,password)){
                if (cursor != null &&cursor.moveToFirst()){
                    int userId = cursor.getInt(0);
                    String name = cursor.getString(1);
                    String userEmail = cursor.getString(2);
                    String contact = cursor.getString(3);

                    sessionManager.createSession(userId, name, userEmail, contact);
                    startActivity(new Intent(this, MainActivity.class));
                    finish();
                }else {
                    Ui.toast(this,"Invalid email or password");
                }
        }
    }

    // Validate login fields
    private boolean validateForm() {

        return Validation.email(binding.etLoginEmail)
                && Validation.password(binding.etLoginPassword);
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}