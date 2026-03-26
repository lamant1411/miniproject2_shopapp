package com.example.miniproject2_shopapp;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.miniproject2_shopapp.adapter.CategoryAdapter;
import com.example.miniproject2_shopapp.data.AppDatabase;
import com.example.miniproject2_shopapp.databinding.ActivityCategoryListBinding;
import java.util.ArrayList;

public class CategoryListActivity extends AppCompatActivity {
    private ActivityCategoryListBinding binding;
    private AppDatabase db;
    private CategoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCategoryListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = AppDatabase.getDatabase(this);
        binding.rvCategories.setLayoutManager(new LinearLayoutManager(this));

        adapter = new CategoryAdapter(new ArrayList<>(), category -> {
            Intent intent = new Intent(CategoryListActivity.this, ProductListActivity.class);
            intent.putExtra("CATEGORY_ID", category.id);
            startActivity(intent);
        });
        binding.rvCategories.setAdapter(adapter);

        loadCategories();
    }

    private void loadCategories() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            adapter.setCategories(db.categoryDao().getAllCategories());
        });
    }
}