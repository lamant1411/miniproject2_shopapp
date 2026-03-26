package com.example.miniproject2_shopapp;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.miniproject2_shopapp.adapter.ProductAdapter;
import com.example.miniproject2_shopapp.data.AppDatabase;
import com.example.miniproject2_shopapp.databinding.ActivityProductListBinding;
import java.util.ArrayList;

public class ProductListActivity extends AppCompatActivity {
    private ActivityProductListBinding binding;
    private AppDatabase db;
    private ProductAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProductListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = AppDatabase.getDatabase(this);
        binding.rvProducts.setLayoutManager(new LinearLayoutManager(this));
        
        adapter = new ProductAdapter(new ArrayList<>(), product -> {
            Intent intent = new Intent(ProductListActivity.this, ProductDetailActivity.class);
            intent.putExtra("PRODUCT_ID", product.id);
            startActivity(intent);
        });
        binding.rvProducts.setAdapter(adapter);

        loadProducts();
    }

    private void loadProducts() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            int categoryId = getIntent().getIntExtra("CATEGORY_ID", -1);
            if (categoryId != -1) {
                adapter.setProducts(db.productDao().getProductsByCategory(categoryId));
            } else {
                adapter.setProducts(db.productDao().getAllProducts());
            }
        });
    }
}