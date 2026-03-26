package com.example.miniproject2_shopapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.miniproject2_shopapp.data.AppDatabase;
import com.example.miniproject2_shopapp.data.entity.Order;
import com.example.miniproject2_shopapp.data.entity.OrderDetail;
import com.example.miniproject2_shopapp.data.entity.Product;
import com.example.miniproject2_shopapp.databinding.ActivityProductDetailBinding;
import com.example.miniproject2_shopapp.utils.SessionManager;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ProductDetailActivity extends AppCompatActivity {
    private ActivityProductDetailBinding binding;
    private AppDatabase db;
    private SessionManager sessionManager;
    private Product currentProduct;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProductDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = AppDatabase.getDatabase(this);
        sessionManager = new SessionManager(this);

        int productId = getIntent().getIntExtra("PRODUCT_ID", -1);
        loadProduct(productId);

        binding.btnAddToCart.setOnClickListener(v -> {
            if (!sessionManager.isLoggedIn()) {
                startActivity(new Intent(this, LoginActivity.class));
            } else {
                addToCart();
            }
        });

        binding.btnGoToCart.setOnClickListener(v -> {
            if (!sessionManager.isLoggedIn()) {
                startActivity(new Intent(this, LoginActivity.class));
            } else {
                startActivity(new Intent(this, CartActivity.class));
            }
        });
    }

    private void loadProduct(int productId) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            currentProduct = db.productDao().getProductById(productId);
            runOnUiThread(() -> {
                if (currentProduct != null) {
                    binding.tvDetailName.setText(currentProduct.name);
                    binding.tvDetailPrice.setText(String.format("$%.2f", currentProduct.price));
                    binding.tvDetailDescription.setText("Category ID: " + currentProduct.categoryId);
                }
            });
        });
    }

    private void addToCart() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            int userId = sessionManager.getUserId();
            Order pendingOrder = db.orderDao().getPendingOrderByUserId(userId);

            long orderId;
            if (pendingOrder == null) {
                String currentDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
                pendingOrder = new Order(userId, currentDate, "Pending");
                orderId = db.orderDao().insert(pendingOrder);
            } else {
                orderId = pendingOrder.id;
            }

            OrderDetail detail = db.orderDetailDao().getOrderDetailByOrderAndProduct((int) orderId, currentProduct.id);
            if (detail == null) {
                detail = new OrderDetail((int) orderId, currentProduct.id, 1, currentProduct.price);
                db.orderDetailDao().insert(detail);
            } else {
                db.orderDetailDao().incrementQuantity(detail.id, 1);
            }

            runOnUiThread(() -> {
                Toast.makeText(this, "Added to cart", Toast.LENGTH_SHORT).show();
            });
        });
    }
}