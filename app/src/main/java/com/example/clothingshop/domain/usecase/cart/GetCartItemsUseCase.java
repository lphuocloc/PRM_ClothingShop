package com.example.clothingshop.domain.usecase.cart;

import com.example.clothingshop.data.repository.CartRepository;
import com.example.clothingshop.data.repository.ColorRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.data.repository.SizeRepository;
import com.example.clothingshop.domain.model.Cart;
import com.example.clothingshop.domain.model.CartItem;
import com.example.clothingshop.domain.model.Color;
import com.example.clothingshop.domain.model.Size;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public class GetCartItemsUseCase {
    private final CartRepository cartRepository;
    private final ColorRepository colorRepository;
    private final SizeRepository sizeRepository;

    public GetCartItemsUseCase(CartRepository cartRepository,
                               ColorRepository colorRepository,
                               SizeRepository sizeRepository) {
        this.cartRepository = cartRepository;
        this.colorRepository = colorRepository;
        this.sizeRepository = sizeRepository;
    }

    public void execute(String userId, final UseCaseCallback<List<CartItem>> callback) {
        android.util.Log.d("GetCartItemsUseCase", "execute with userId: " + userId);
        
        cartRepository.getCart(userId, new RepositoryCallback<Cart>() {
            @Override
            public void onSuccess(Cart cart) {
                if (cart == null) {
                    android.util.Log.e("GetCartItemsUseCase", "Cart is null");
                    callback.onError("Giỏ hàng không tồn tại");
                    return;
                }
                
                android.util.Log.d("GetCartItemsUseCase", "Got cart with userId: " + cart.getUserId());
                List<CartItem> items = cart.getItems();
                
                if (items == null) {
                    android.util.Log.e("GetCartItemsUseCase", "Items list is null");
                    callback.onSuccess(new ArrayList<>());
                    return;
                }
                
                android.util.Log.d("GetCartItemsUseCase", "Items count: " + items.size());

                if (items.isEmpty()) {
                    android.util.Log.d("GetCartItemsUseCase", "Cart is empty");
                    callback.onSuccess(items);
                    return;
                }

                // Kiểm tra nếu không có colorRepository hoặc sizeRepository (có thể xảy ra trong checkout)
                if (colorRepository == null || sizeRepository == null) {
                    android.util.Log.d("GetCartItemsUseCase", "colorRepository or sizeRepository is null, returning items without color/size info");
                    callback.onSuccess(items);
                    return;
                }

                // Cập nhật thông tin màu và kích thước cho mỗi item
                CountDownLatch latch = new CountDownLatch(items.size() * 2); // Cho cả màu và kích thước
                AtomicInteger errorCount = new AtomicInteger(0);

                for (CartItem item : items) {
                    // Lấy thông tin màu
                    colorRepository.getColorById(item.getColorId(), new RepositoryCallback<Color>() {
                        @Override
                        public void onSuccess(Color color) {
                            if (color != null) {
                                item.setColorName(color.getName());
                                item.setColorCode(color.getCode());
                            }
                            latch.countDown();
                        }

                        @Override
                        public void onError(String message) {
                            android.util.Log.e("GetCartItemsUseCase", "Error getting color: " + message);
                            errorCount.incrementAndGet();
                            latch.countDown();
                        }
                    });

                    // Lấy thông tin kích thước
                    sizeRepository.getSizeById(item.getSizeId(), new RepositoryCallback<Size>() {
                        @Override
                        public void onSuccess(Size size) {
                            if (size != null) {
                                item.setSizeName(size.getName());
                            }
                            latch.countDown();
                        }

                        @Override
                        public void onError(String message) {
                            android.util.Log.e("GetCartItemsUseCase", "Error getting size: " + message);
                            errorCount.incrementAndGet();
                            latch.countDown();
                        }
                    });
                }

                // Chờ tất cả các callback hoàn thành
                new Thread(() -> {
                    try {
                        latch.await();
                        if (errorCount.get() > 0) {
                            android.util.Log.w("GetCartItemsUseCase", "Completed with " + errorCount.get() + " errors");
                            callback.onSuccess(items); // Vẫn trả về dữ liệu dù có lỗi
                        } else {
                            android.util.Log.d("GetCartItemsUseCase", "Successfully loaded all color and size info");
                            callback.onSuccess(items);
                        }
                    } catch (InterruptedException e) {
                        android.util.Log.e("GetCartItemsUseCase", "InterruptedException", e);
                        callback.onError("Lỗi khi lấy thông tin chi tiết giỏ hàng");
                    }
                }).start();
            }

            @Override
            public void onError(String message) {
                android.util.Log.e("GetCartItemsUseCase", "Error getting cart: " + message);
                callback.onError("Không thể tải giỏ hàng: " + message);
            }
        });
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}