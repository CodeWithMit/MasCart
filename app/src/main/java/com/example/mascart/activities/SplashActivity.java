package com.example.mascart.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.mascart.R;
import com.example.mascart.databinding.ActivitySplashBinding;
import com.example.mascart.utils.SessionManager;

public class SplashActivity extends AppCompatActivity {

    private ActivitySplashBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding= ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        ImageView ivLogo = findViewById(R.id.iv_splash_logo);
        TextView tvTitle = findViewById(R.id.tv_splash_title);

        // Animate logo and title
        ivLogo.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(800)
                .start();

        tvTitle.animate()
                .alpha(1f)
                .setStartDelay(300)
                .setDuration(600)
                .start();

        // Navigate to MainActivity after 2 seconds
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SessionManager sessionManager= SessionManager.getInstance(this);
            if (!sessionManager.isLoggedIn()){
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            }else{
                Intent intent = new Intent(SplashActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        }, 2000);
    }
}