package com.example.miniproject2_shopapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.miniproject2_shopapp.adapter.CartAdapter;
import com.example.miniproject2_shopapp.data.AppDatabase;
import com.example.miniproject2_shopapp.data.entity.Order;
import com.example.miniproject2_shopapp.data.entity.OrderDetail;
import com.example.miniproject2_shopapp.databinding.ActivityCartBinding;
import com.example.miniproject2_shopapp.utils.SessionManager;
import java.util.ArrayList;
import java.util.List;

public class CartActivity extends AppCompatActivity {
    private ActivityCartBinding binding;
    private AppDatabase db;
    private SessionManager sessionManager;
    private CartAdapter adapter;
    private Order currentOrder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCartBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = AppDatabase.getDatabase(this);
        sessionManager = new SessionManager(this);

        binding.rvCartItems.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CartAdapter(new ArrayList<>(), db);
        binding.rvCartItems.setAdapter(adapter);

        loadCart();

        binding.btnCheckout.setOnClickListener(v -> {
            checkout();
        });
    }

    private void loadCart() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            int userId = sessionManager.getUserId();
            currentOrder = db.orderDao().getPendingOrderByUserId(userId);
            if (currentOrder != null) {
                List<OrderDetail> details = db.orderDetailDao().getOrderDetailsByOrderId(currentOrder.id);
                double total = 0;
                for (OrderDetail d : details) {
                    total += d.unitPrice * d.quantity;
                }
                double finalTotal = total;
                runOnUiThread(() -> {
                    adapter.setOrderDetails(details);
                    binding.tvCartTotal.setText(String.format("$%.2f", finalTotal));
                });
            }
        });
    }

    private void checkout() {
        if (currentOrder == null) {
            Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show();
            return;
        }
        AppDatabase.databaseWriteExecutor.execute(() -> {
            currentOrder.status = "Paid";
            db.orderDao().update(currentOrder);
            runOnUiThread(() -> {
                Toast.makeText(this, "Payment successful!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, InvoiceActivity.class);
                intent.putExtra("ORDER_ID", currentOrder.id);
                startActivity(intent);
                finish();
            });
        });
    }
}