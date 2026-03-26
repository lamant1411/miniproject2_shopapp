package com.example.miniproject2_shopapp;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.miniproject2_shopapp.adapter.CartAdapter;
import com.example.miniproject2_shopapp.data.AppDatabase;
import com.example.miniproject2_shopapp.data.entity.Order;
import com.example.miniproject2_shopapp.data.entity.OrderDetail;
import com.example.miniproject2_shopapp.databinding.ActivityInvoiceBinding;
import java.util.ArrayList;
import java.util.List;

public class InvoiceActivity extends AppCompatActivity {
    private ActivityInvoiceBinding binding;
    private AppDatabase db;
    private CartAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityInvoiceBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = AppDatabase.getDatabase(this);
        int orderId = getIntent().getIntExtra("ORDER_ID", -1);

        binding.rvInvoiceItems.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CartAdapter(new ArrayList<>(), db);
        binding.rvInvoiceItems.setAdapter(adapter);

        loadInvoice(orderId);

        binding.btnCloseInvoice.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
        });
    }

    private void loadInvoice(int orderId) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Order order = db.orderDao().getOrderById(orderId);
            List<OrderDetail> details = db.orderDetailDao().getOrderDetailsByOrderId(orderId);
            
            double total = 0;
            for (OrderDetail d : details) {
                total += d.unitPrice * d.quantity;
            }
            double finalTotal = total;

            runOnUiThread(() -> {
                if (order != null) {
                    binding.tvInvoiceId.setText("Order ID: #" + order.id);
                    binding.tvInvoiceDate.setText("Date: " + order.orderDate);
                    adapter.setOrderDetails(details);
                    binding.tvInvoiceTotal.setText(String.format("$%.2f", finalTotal));
                }
            });
        });
    }
}