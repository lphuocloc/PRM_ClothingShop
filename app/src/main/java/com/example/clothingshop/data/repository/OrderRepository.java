package com.example.clothingshop.data.repository;

import android.content.Context;

import com.example.clothingshop.data.dao.OrderDao;
import com.example.clothingshop.data.dao.OrderItemDao;
import com.example.clothingshop.data.database.ClothingDatabase;
import com.example.clothingshop.data.database.DatabaseProvider;
import com.example.clothingshop.domain.model.Order;
import com.example.clothingshop.domain.model.OrderItem;
import com.example.clothingshop.domain.model.OrderWithItems;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class OrderRepository {
    private final OrderDao orderDao;
    private final OrderItemDao orderItemDao;
    private final Executor executor;

    public OrderRepository(Context context) {
        ClothingDatabase database = DatabaseProvider.getInstance(context);
        orderDao = database.orderDao();
        orderItemDao = database.orderItemDao();
        executor = Executors.newSingleThreadExecutor();
    }

    public void getAllOrders(RepositoryCallback<List<Order>> callback) {
        executor.execute(() -> {
            try {
                List<Order> orders = orderDao.getAllOrders();
                callback.onSuccess(orders);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }
    
    public void getRecentOrders(int limit, RepositoryCallback<List<Order>> callback) {
        executor.execute(() -> {
            try {
                // Trong trường hợp thực tế, bạn sẽ gọi orderDao.getRecentOrders(limit)
                // Nhưng vì chúng ta chưa có phương thức đó, tạm thời lấy tất cả và giới hạn kết quả
                List<Order> allOrders = orderDao.getAllOrders();
                List<Order> recentOrders = new ArrayList<>();
                
                int count = Math.min(limit, allOrders.size());
                for (int i = 0; i < count; i++) {
                    recentOrders.add(allOrders.get(i));
                }
                
                callback.onSuccess(recentOrders);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getOrderById(String id, RepositoryCallback<Order> callback) {
        executor.execute(() -> {
            try {
                Order order = orderDao.getOrderById(id);
                callback.onSuccess(order);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getOrderWithItems(String id, RepositoryCallback<OrderWithItems> callback) {
        executor.execute(() -> {
            try {
                OrderWithItems orderWithItems = orderDao.getOrderWithItems(id);
                callback.onSuccess(orderWithItems);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getOrdersByCustomerId(String customerId, RepositoryCallback<List<Order>> callback) {
        executor.execute(() -> {
            try {
                List<Order> orders = orderDao.getOrdersByCustomerId(customerId);
                callback.onSuccess(orders);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void insertOrder(Order order, List<OrderItem> items, RepositoryCallback<String> callback) {
        executor.execute(() -> {
            try {
                if (order.getId() == null) {
                    order.setId(UUID.randomUUID().toString());
                }
                orderDao.insert(order);

                if (items != null && !items.isEmpty()) {
                    for (OrderItem item : items) {
                        if (item.getId() == null) {
                            item.setId(UUID.randomUUID().toString());
                        }
                        item.setOrderId(order.getId());
                    }
                    orderItemDao.insertAll(items);
                }

                callback.onSuccess(order.getId());
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void updateOrder(Order order, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                orderDao.update(order);

                // Lưu lịch sử trạng thái
                com.example.clothingshop.data.dao.OrderStatusHistoryDao historyDao =
                        DatabaseProvider.getInstance(com.example.clothingshop.MyApp.getContext()).orderStatusHistoryDao();
                historyDao.insert(new com.example.clothingshop.domain.model.OrderStatusHistory(
                        order.getId(), order.getStatus(), new java.util.Date()));

                // Phát broadcast
                android.content.Intent intent = new android.content.Intent("com.example.clothingshop.ORDER_STATUS_CHANGED");
                intent.putExtra("orderId", order.getId());
                intent.putExtra("status", order.getStatus());
                android.content.Context ctx = com.example.clothingshop.MyApp.getContext();
                ctx.sendBroadcast(intent);
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void deleteOrder(Order order, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                orderDao.delete(order);
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getOrderItems(String orderId, RepositoryCallback<List<OrderItem>> callback) {
        executor.execute(() -> {
            try {
                List<OrderItem> items = orderItemDao.getOrderItemsByOrderId(orderId);
                callback.onSuccess(items);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getOrderTimeline(String orderId, RepositoryCallback<List<String>> callback) {
        executor.execute(() -> {
            try {
                Order order = orderDao.getOrderById(orderId);
                if (order == null) {
                    callback.onError("Không tìm thấy đơn hàng");
                    return;
                }
                com.example.clothingshop.data.dao.OrderStatusHistoryDao historyDao =
                        DatabaseProvider.getInstance(com.example.clothingshop.MyApp.getContext()).orderStatusHistoryDao();
                java.util.List<com.example.clothingshop.domain.model.OrderStatusHistory> histories = historyDao.getTimeline(orderId);
                java.util.List<String> timeline = new java.util.ArrayList<>();
                for (com.example.clothingshop.domain.model.OrderStatusHistory h : histories) {
                    timeline.add(h.status + " (" + new java.text.SimpleDateFormat("dd/MM HH:mm").format(h.changedOn) + ")");
                }
                callback.onSuccess(timeline);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }
}