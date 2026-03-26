package com.example.miniproject2_shopapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import com.example.miniproject2_shopapp.databinding.ActivityMainBinding;
import com.example.miniproject2_shopapp.utils.SessionManager;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);

        updateUI();

        binding.btnLogin.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
        });

        binding.btnViewProducts.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, ProductListActivity.class));
        });

        binding.btnViewCategories.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, CategoryListActivity.class));
        });

        binding.btnLogout.setOnClickListener(v -> {
            sessionManager.logoutUser();
            updateUI();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateUI();
    }

    private void updateUI() {
        if (sessionManager.isLoggedIn()) {
            binding.tvWelcome.setText("Welcome, " + sessionManager.getUserName());
            binding.btnLogin.setVisibility(View.GONE);
            binding.btnLogout.setVisibility(View.VISIBLE);
        } else {
            binding.tvWelcome.setText("Welcome to Shop App");
            binding.btnLogin.setVisibility(View.VISIBLE);
            binding.btnLogout.setVisibility(View.GONE);
        }
    }
}