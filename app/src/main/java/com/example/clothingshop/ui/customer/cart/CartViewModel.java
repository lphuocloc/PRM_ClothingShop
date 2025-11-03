package com.example.clothingshop.ui.customer.cart;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.data.local.SharedPreferencesHelper;
import com.example.clothingshop.data.repository.CartRepository;
import com.example.clothingshop.data.repository.ColorRepository;
import com.example.clothingshop.data.repository.SizeRepository;
import com.example.clothingshop.data.repository.VariantRepository;
import com.example.clothingshop.domain.model.CartItem;
import com.example.clothingshop.domain.usecase.cart.CalculateCartTotalUseCase;
import com.example.clothingshop.domain.usecase.cart.GetCartItemsUseCase;
import com.example.clothingshop.domain.usecase.cart.RemoveFromCartUseCase;
import com.example.clothingshop.domain.usecase.cart.UpdateCartItemQuantityUseCase;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CartViewModel extends ViewModel {
    private final SharedPreferencesHelper preferencesHelper;
    private final CartRepository cartRepository;
    private final GetCartItemsUseCase getCartItemsUseCase;
    private final UpdateCartItemQuantityUseCase updateCartItemQuantityUseCase;
    private final RemoveFromCartUseCase removeFromCartUseCase;
    private final CalculateCartTotalUseCase calculateCartTotalUseCase;
    
    private final MutableLiveData<List<CartItem>> cartItems = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> totalPrice = new MutableLiveData<>("0 đ");
    private final MutableLiveData<Boolean> isEmpty = new MutableLiveData<>(true);
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    
    // Flag để prevent multiple simultaneous operations
    private boolean isLoadingCart = false;
    
    // Timeout handler để prevent ANR
    private android.os.Handler timeoutHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private Runnable timeoutRunnable;

    public CartViewModel(Context context) {
        preferencesHelper = new SharedPreferencesHelper(context);
        cartRepository = new CartRepository(context);
        ColorRepository colorRepository = new ColorRepository(context);
        SizeRepository sizeRepository = new SizeRepository(context);
        VariantRepository variantRepository = new VariantRepository(context);
        
        getCartItemsUseCase = new GetCartItemsUseCase(
                cartRepository, colorRepository, sizeRepository);
        updateCartItemQuantityUseCase = new UpdateCartItemQuantityUseCase(cartRepository, variantRepository);
        removeFromCartUseCase = new RemoveFromCartUseCase(cartRepository);
        calculateCartTotalUseCase = new CalculateCartTotalUseCase(cartRepository);
    }

    public void loadCartItems() {
        loadCartItems(false);
    }
    
    /**
     * Tải danh sách sản phẩm trong giỏ hàng
     * @param forceRefresh Nếu true, sẽ bỏ qua cache và tải lại từ SharedPreferences
     */
    public void loadCartItems(boolean forceRefresh) {
        android.util.Log.d("CartViewModel", "loadCartItems called - isLoadingCart: " + isLoadingCart + ", forceRefresh: " + forceRefresh);
        
        // Reset isLoadingCart flag regardless of previous state to avoid deadlock
        isLoadingCart = false;
        
        // Set loading state
        isLoadingCart = true;
        isLoading.postValue(true);
        String userId = preferencesHelper.getCurrentUserId();
        
        android.util.Log.d("CartViewModel", "loadCartItems - userId: " + userId);
        
        // Xóa cache nếu cần refresh
        if (forceRefresh) {
            android.util.Log.d("CartViewModel", "Forcing refresh - clearing cache");
            cartRepository.clearCache();
        }
        
        // Cancel any previous timeout
        if (timeoutRunnable != null) {
            timeoutHandler.removeCallbacks(timeoutRunnable);
        }
        
        // Add timeout protection
        timeoutRunnable = () -> {
            if (isLoadingCart) {
                android.util.Log.w("CartViewModel", "loadCartItems TIMEOUT - forcing reset");
                isLoadingCart = false;
                isLoading.postValue(false);
                errorMessage.postValue("Timeout loading cart items");
            }
        };
        timeoutHandler.postDelayed(timeoutRunnable, 5000); // 5 seconds timeout
        
        getCartItemsUseCase.execute(userId, new GetCartItemsUseCase.UseCaseCallback<List<CartItem>>() {
            @Override
            public void onSuccess(List<CartItem> result) {
                android.util.Log.d("CartViewModel", "loadCartItems SUCCESS - items count: " + (result != null ? result.size() : 0));
                
                if (result != null) {
                    for (CartItem item : result) {
                        android.util.Log.d("CartViewModel", "Loaded cart item: " + item.getId() + " - " + item.getProductName());
                    }
                }
                
                cartItems.postValue(result);
                isEmpty.postValue(result.isEmpty());
                
                // Tính tổng tiền
                calculateTotal();
                
                isLoading.postValue(false);
                isLoadingCart = false;
            }

            @Override
            public void onError(String message) {
                android.util.Log.e("CartViewModel", "loadCartItems ERROR: " + message);
                errorMessage.postValue(message);
                isLoading.postValue(false);
                isLoadingCart = false;
            }
        });
    }
    
    public void updateItemQuantity(String cartItemId, int newQuantity) {
        if (newQuantity <= 0) {
            removeCartItem(cartItemId);
            return;
        }
        
        isLoading.postValue(true);
        String userId = preferencesHelper.getCurrentUserId();
        
        updateCartItemQuantityUseCase.execute(userId, cartItemId, newQuantity, 
                new UpdateCartItemQuantityUseCase.UseCaseCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                // Cập nhật lại danh sách giỏ hàng
                loadCartItems();
            }

            @Override
            public void onError(String message) {
                errorMessage.postValue(message);
                isLoading.postValue(false);
            }
        });
    }
    
    public void removeCartItem(String cartItemId) {
        android.util.Log.d("CartViewModel", "removeCartItem called - cartItemId: " + cartItemId);
        
        isLoading.postValue(true);
        String userId = preferencesHelper.getCurrentUserId();
        
        android.util.Log.d("CartViewModel", "Current userId: " + userId);
        
        removeFromCartUseCase.execute(userId, cartItemId, 
                new RemoveFromCartUseCase.UseCaseCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                android.util.Log.d("CartViewModel", "removeCartItem SUCCESS - reloading cart items");
                // Cập nhật lại danh sách giỏ hàng
                loadCartItems();
            }

            @Override
            public void onError(String message) {
                android.util.Log.e("CartViewModel", "removeCartItem ERROR: " + message);
                errorMessage.postValue(message);
                isLoading.postValue(false);
            }
        });
    }
    
    private void calculateTotal() {
        String userId = preferencesHelper.getCurrentUserId();
        
        calculateCartTotalUseCase.execute(userId, 
                new CalculateCartTotalUseCase.UseCaseCallback<CalculateCartTotalUseCase.CartTotal>() {
            @Override
            public void onSuccess(CalculateCartTotalUseCase.CartTotal result) {
                String formattedTotal = String.format(Locale.getDefault(), "%,.0f đ", result.getTotal());
                totalPrice.postValue(formattedTotal);
            }

            @Override
            public void onError(String message) {
                errorMessage.postValue(message);
            }
        });
    }
    
    // Getter methods
    public LiveData<List<CartItem>> getCartItems() {
        return cartItems;
    }
    
    public LiveData<String> getTotalPrice() {
        return totalPrice;
    }
    
    public LiveData<Boolean> getIsEmpty() {
        return isEmpty;
    }
    
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }
    
    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }
    
    public static class Factory implements ViewModelProvider.Factory {
        private final Context context;

        public Factory(Context context) {
            this.context = context;
        }

        @NonNull
        @Override
        @SuppressWarnings("unchecked")
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (modelClass.isAssignableFrom(CartViewModel.class)) {
                return (T) new CartViewModel(context);
            }
            throw new IllegalArgumentException("Unknown ViewModel class");
        }
    }
} 