package com.example.clothingshop.data.repository;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.example.clothingshop.domain.model.Cart;
import com.example.clothingshop.domain.model.CartItem;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class CartRepository {
    private static final String PREF_NAME = "cart_preferences";
    private static final String KEY_CART = "cart_items";

    private final Context context;
    private final Executor executor;
    private final Gson gson;

    // Lưu cache của giỏ hàng hiện tại
    private Cart currentCart;
    
    // Cờ để kiểm soát việc sử dụng cache
    private boolean useCache = true;

    public CartRepository(Context context) {
        this.context = context;
        this.executor = Executors.newSingleThreadExecutor();
        this.gson = new Gson();
    }

    // Lấy giỏ hàng cho customer hoặc guest
    public void getCart(String userId, RepositoryCallback<Cart> callback) {
        executor.execute(() -> {
            try {
                // Nếu đã cache và cho phép sử dụng cache, trả về cache
                if (useCache && currentCart != null) {
                    callback.onSuccess(currentCart);
                    return;
                }

                Cart cart;
                if (userId != null) {
                    // Nếu là customer, lấy từ SharedPreferences với userId
                    cart = loadCustomerCart(userId);
                } else {
                    // Nếu là guest, lấy từ SharedPreferences chung
                    cart = loadGuestCart();
                }

                currentCart = cart;
                callback.onSuccess(cart);
            } catch (Exception e) {
                callback.onError("Không thể tải giỏ hàng: " + e.getMessage());
            }
        });
    }

    // Lưu giỏ hàng
    public void saveCart(Cart cart, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                currentCart = cart;

                if (cart.getUserId() != null) {
                    // Lưu giỏ hàng customer
                    saveCustomerCart(cart);
                } else {
                    // Lưu giỏ hàng guest
                    saveGuestCart(cart);
                }

                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError("Không thể lưu giỏ hàng: " + e.getMessage());
            }
        });
    }
    
    /**
     * Đảm bảo giỏ hàng được lưu trữ bền vững (persistence)
     * Phương thức này sẽ tải giỏ hàng từ SharedPreferences và lưu lại ngay lập tức
     * để đảm bảo dữ liệu giỏ hàng không bị mất khi chuyển giữa các màn hình
     * @param userId ID của người dùng
     */
    public void ensureCartPersistence(String userId) {
        Log.d("CartRepository", "Ensuring cart persistence for user: " + userId);
        
        // Vô hiệu hóa cache tạm thời để đảm bảo tải dữ liệu mới nhất
        disableCache();
        
        getCart(userId, new RepositoryCallback<Cart>() {
            @Override
            public void onSuccess(Cart cart) {
                if (cart != null) {
                    saveCart(cart, new RepositoryCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            Log.d("CartRepository", "Cart persistence ensured successfully");
                            // Kích hoạt lại cache sau khi đã lưu
                            enableCache();
                        }
                        
                        @Override
                        public void onError(String message) {
                            Log.e("CartRepository", "Failed to ensure cart persistence: " + message);
                            // Kích hoạt lại cache ngay cả khi có lỗi
                            enableCache();
                        }
                    });
                } else {
                    Log.d("CartRepository", "No cart to ensure persistence for");
                    enableCache();
                }
            }
            
            @Override
            public void onError(String message) {
                Log.e("CartRepository", "Error loading cart for persistence: " + message);
                enableCache();
            }
        });
    }

    // Thêm sản phẩm vào giỏ
    public void addToCart(String userId, CartItem item, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                getCart(userId, new RepositoryCallback<Cart>() {
                    @Override
                    public void onSuccess(Cart cart) {
                        // Kiểm tra xem sản phẩm đã có trong giỏ hàng chưa
                        boolean found = false;
                        for (CartItem existingItem : cart.getItems()) {
                            if (existingItem.getVariantId() != null && 
                                existingItem.getVariantId().equals(item.getVariantId())) {
                                // Nếu đã có, tăng số lượng
                                existingItem.setQuantity(existingItem.getQuantity() + item.getQuantity());
                                found = true;
                                break;
                            }
                        }

                        // Nếu chưa có, thêm mới
                        if (!found) {
                            cart.getItems().add(item);
                        }

                        // Lưu giỏ hàng
                        saveCart(cart, new RepositoryCallback<Void>() {
                            @Override
                            public void onSuccess(Void result) {
                                callback.onSuccess(null);
                            }

                            @Override
                            public void onError(String message) {
                                callback.onError(message);
                            }
                        });
                    }

                    @Override
                    public void onError(String message) {
                        callback.onError(message);
                    }
                });
            } catch (Exception e) {
                callback.onError("Không thể thêm vào giỏ hàng: " + e.getMessage());
            }
        });
    }

    // Cập nhật số lượng sản phẩm trong giỏ
    public void updateCartItemQuantity(String userId, String itemId, int newQuantity, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                getCart(userId, new RepositoryCallback<Cart>() {
                    @Override
                    public void onSuccess(Cart cart) {
                        // Tìm sản phẩm trong giỏ hàng
                        boolean found = false;
                        for (CartItem existingItem : cart.getItems()) {
                            if (existingItem.getId().equals(itemId)) {
                                // Cập nhật số lượng
                                existingItem.setQuantity(newQuantity);
                                found = true;
                                break;
                            }
                        }

                        if (!found) {
                            callback.onError("Không tìm thấy sản phẩm trong giỏ hàng");
                            return;
                        }

                        // Lưu giỏ hàng
                        saveCart(cart, new RepositoryCallback<Void>() {
                            @Override
                            public void onSuccess(Void result) {
                                callback.onSuccess(null);
                            }

                            @Override
                            public void onError(String message) {
                                callback.onError(message);
                            }
                        });
                    }

                    @Override
                    public void onError(String message) {
                        callback.onError(message);
                    }
                });
            } catch (Exception e) {
                callback.onError("Không thể cập nhật giỏ hàng: " + e.getMessage());
            }
        });
    }

    // Xóa sản phẩm khỏi giỏ
    public void removeFromCart(String userId, String itemId, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                getCart(userId, new RepositoryCallback<Cart>() {
                    @Override
                    public void onSuccess(Cart cart) {
                        // Tìm và xóa sản phẩm khỏi giỏ hàng
                        boolean removed = cart.getItems().removeIf(item -> item.getId().equals(itemId));

                        if (!removed) {
                            callback.onError("Không tìm thấy sản phẩm trong giỏ hàng");
                            return;
                        }

                        // Lưu giỏ hàng
                        saveCart(cart, new RepositoryCallback<Void>() {
                            @Override
                            public void onSuccess(Void result) {
                                callback.onSuccess(null);
                            }

                            @Override
                            public void onError(String message) {
                                callback.onError(message);
                            }
                        });
                    }

                    @Override
                    public void onError(String message) {
                        callback.onError(message);
                    }
                });
            } catch (Exception e) {
                callback.onError("Không thể xóa khỏi giỏ hàng: " + e.getMessage());
            }
        });
    }

    // Xóa toàn bộ giỏ hàng
    public void clearCart(String userId, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                Cart emptyCart = new Cart();
                if (userId != null) {
                    emptyCart.setUserId(userId);
                }
                
                currentCart = emptyCart;
                
                if (userId != null) {
                    saveCustomerCart(emptyCart);
                } else {
                    saveGuestCart(emptyCart);
                }
                
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError("Không thể xóa giỏ hàng: " + e.getMessage());
            }
        });
    }

    // Phương thức hỗ trợ: Tính tổng tiền giỏ hàng
    public void calculateCartTotal(String userId, RepositoryCallback<BigDecimal> callback) {
        executor.execute(() -> {
            try {
                getCart(userId, new RepositoryCallback<Cart>() {
                    @Override
                    public void onSuccess(Cart cart) {
                        BigDecimal total = BigDecimal.ZERO;
                        
                        for (CartItem item : cart.getItems()) {
                            if (item.getUnitPrice() != null) {
                                BigDecimal itemTotal = item.getUnitPrice().multiply(new BigDecimal(item.getQuantity()));
                                total = total.add(itemTotal);
                            }
                        }
                        
                        callback.onSuccess(total);
                    }

                    @Override
                    public void onError(String message) {
                        callback.onError(message);
                    }
                });
            } catch (Exception e) {
                callback.onError("Không thể tính tổng giỏ hàng: " + e.getMessage());
            }
        });
    }

    // Phương thức hỗ trợ: Lấy giỏ hàng customer
    private Cart loadCustomerCart(String userId) {
        if (userId == null) return new Cart();
        
        SharedPreferences preferences = context.getSharedPreferences(PREF_NAME + "_" + userId, Context.MODE_PRIVATE);
        String cartJson = preferences.getString(KEY_CART, null);

        if (cartJson == null) {
            Cart cart = new Cart();
            cart.setUserId(userId);
            return cart;
        }

        try {
            Type cartType = new TypeToken<Cart>() {}.getType();
            Cart cart = gson.fromJson(cartJson, cartType);
            ensureCartItemsHaveIds(cart); // Đảm bảo tất cả items có ID
            
            // Đảm bảo userId được set
            if (cart.getUserId() == null) {
                cart.setUserId(userId);
            }
            
            return cart;
        } catch (Exception e) {
            Log.e("CartRepository", "Error deserializing customer cart", e);
            Cart cart = new Cart();
            cart.setUserId(userId);
            return cart;
        }
    }

    private Cart loadGuestCart() {
        SharedPreferences preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String cartJson = preferences.getString(KEY_CART, null);

        if (cartJson == null) {
            return new Cart();
        }

        try {
            Type cartType = new TypeToken<Cart>() {}.getType();
            Cart cart = gson.fromJson(cartJson, cartType);
            ensureCartItemsHaveIds(cart); // Đảm bảo tất cả items có ID
            return cart;
        } catch (Exception e) {
            Log.e("CartRepository", "Error deserializing cart", e);
            return new Cart();
        }
    }

    // Đảm bảo tất cả cart items có ID hợp lệ
    private void ensureCartItemsHaveIds(Cart cart) {
        if (cart != null && cart.getItems() != null) {
            for (CartItem item : cart.getItems()) {
                if (item.getId() == null || item.getId().isEmpty()) {
                    item.setId(java.util.UUID.randomUUID().toString());
                    Log.d("CartRepository", "Generated new ID for cart item: " + item.getId());
                }
            }
        }
    }

    // Phương thức hỗ trợ: Lưu giỏ hàng guest
    private void saveGuestCart(Cart cart) {
        SharedPreferences preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();

        String cartJson = gson.toJson(cart);
        editor.putString(KEY_CART, cartJson);
        editor.apply();
    }

    // Phương thức hỗ trợ: Lưu giỏ hàng customer
    private void saveCustomerCart(Cart cart) {
        String userId = cart.getUserId();
        if (userId == null) return;

        SharedPreferences preferences = context.getSharedPreferences(PREF_NAME + "_" + userId, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();

        String cartJson = gson.toJson(cart);
        editor.putString(KEY_CART, cartJson);
        editor.apply();
    }

    /**
     * Xóa cache giỏ hàng, buộc phải tải lại từ SharedPreferences
     */
    public void clearCache() {
        android.util.Log.d("CartRepository", "Clearing cart cache");
        currentCart = null;
    }
    
    /**
     * Vô hiệu hóa cache tạm thời, buộc tải lại từ SharedPreferences một lần
     */
    public void disableCache() {
        android.util.Log.d("CartRepository", "Disabling cart cache");
        useCache = false;
    }
    
    /**
     * Kích hoạt lại cache sau khi đã vô hiệu hóa
     */
    public void enableCache() {
        android.util.Log.d("CartRepository", "Enabling cart cache");
        useCache = true;
    }
}