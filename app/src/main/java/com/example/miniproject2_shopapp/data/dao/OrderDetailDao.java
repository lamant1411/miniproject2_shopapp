package com.example.miniproject2_shopapp.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.example.miniproject2_shopapp.data.entity.OrderDetail;
import java.util.List;

@Dao
public interface OrderDetailDao {
    @Insert
    void insert(OrderDetail orderDetail);

    @Query("SELECT * FROM order_details WHERE orderId = :orderId")
    List<OrderDetail> getOrderDetailsByOrderId(int orderId);

    @Query("SELECT * FROM order_details WHERE orderId = :orderId AND productId = :productId LIMIT 1")
    OrderDetail getOrderDetailByOrderAndProduct(int orderId, int productId);

    @Query("UPDATE order_details SET quantity = quantity + :quantity WHERE id = :orderDetailId")
    void incrementQuantity(int orderDetailId, int quantity);
}