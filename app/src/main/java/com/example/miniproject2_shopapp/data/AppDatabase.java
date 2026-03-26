package com.example.miniproject2_shopapp.data;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;
import com.example.miniproject2_shopapp.data.dao.*;
import com.example.miniproject2_shopapp.data.entity.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {User.class, Category.class, Product.class, Order.class, OrderDetail.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {
    public abstract UserDao userDao();
    public abstract CategoryDao categoryDao();
    public abstract ProductDao productDao();
    public abstract OrderDao orderDao();
    public abstract OrderDetailDao orderDetailDao();

    private static volatile AppDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "shop_database")
                            .addCallback(sRoomDatabaseCallback)
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    private static final RoomDatabase.Callback sRoomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            databaseWriteExecutor.execute(() -> {
                // Populate the database in the background
                UserDao userDao = INSTANCE.userDao();
                userDao.insert(new User("admin", "123", "Admin User"));
                userDao.insert(new User("user", "123", "Regular User"));

                CategoryDao categoryDao = INSTANCE.categoryDao();
                categoryDao.insert(new Category("Electronics", "Gadgets and devices"));
                categoryDao.insert(new Category("Clothing", "Apparel and accessories"));

                ProductDao productDao = INSTANCE.productDao();
                productDao.insert(new Product("Smartphone", 500.0, "", 1));
                productDao.insert(new Product("Laptop", 1200.0, "", 1));
                productDao.insert(new Product("T-shirt", 20.0, "", 2));
                productDao.insert(new Product("Jeans", 40.0, "", 2));
            });
        }
    };
}