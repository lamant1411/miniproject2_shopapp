package com.example.miniproject2_shopapp.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.miniproject2_shopapp.data.AppDatabase;
import com.example.miniproject2_shopapp.data.entity.OrderDetail;
import com.example.miniproject2_shopapp.data.entity.Product;
import com.example.miniproject2_shopapp.databinding.ItemCartBinding;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {
    private List<OrderDetail> orderDetails;
    private AppDatabase db;

    public CartAdapter(List<OrderDetail> orderDetails, AppDatabase db) {
        this.orderDetails = orderDetails;
        this.db = db;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCartBinding binding = ItemCartBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new CartViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        OrderDetail detail = orderDetails.get(position);
        
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Product product = db.productDao().getProductById(detail.productId);
            holder.itemView.post(() -> {
                if (product != null) {
                    holder.binding.tvCartProductName.setText(product.name);
                    holder.binding.tvCartProductPrice.setText(String.format("$%.2f x %d", detail.unitPrice, detail.quantity));
                    holder.binding.tvCartItemTotal.setText(String.format("$%.2f", detail.unitPrice * detail.quantity));
                }
            });
        });
    }

    @Override
    public int getItemCount() {
        return orderDetails != null ? orderDetails.size() : 0;
    }

    public void setOrderDetails(List<OrderDetail> orderDetails) {
        this.orderDetails = orderDetails;
        notifyDataSetChanged();
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {
        ItemCartBinding binding;
        public CartViewHolder(ItemCartBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}