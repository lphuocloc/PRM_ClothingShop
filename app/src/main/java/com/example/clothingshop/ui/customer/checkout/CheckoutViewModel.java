package com.example.clothingshop.ui.customer.checkout;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.data.local.SharedPreferencesHelper;
import com.example.clothingshop.data.repository.CartRepository;
import com.example.clothingshop.data.repository.CustomerRepository;
import com.example.clothingshop.data.repository.IdentityRepository;
import com.example.clothingshop.data.repository.OrderRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.data.repository.VariantRepository;
import com.example.clothingshop.domain.model.Address;
import com.example.clothingshop.domain.model.CartItem;
import com.example.clothingshop.domain.model.Customer;
import com.example.clothingshop.domain.usecase.cart.CalculateCartTotalUseCase;
import com.example.clothingshop.domain.usecase.cart.GetCartItemsUseCase;
import com.example.clothingshop.domain.usecase.order.CheckoutUseCase;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CheckoutViewModel extends ViewModel {
    private final SharedPreferencesHelper preferencesHelper;
    private final GetCartItemsUseCase getCartItemsUseCase;
    private final CalculateCartTotalUseCase calculateCartTotalUseCase;
    private final CheckoutUseCase checkoutUseCase;
    private final CustomerRepository customerRepository;
    private final IdentityRepository identityRepository;
    private final MutableLiveData<List<CartItem>> cartItems = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> totalPrice = new MutableLiveData<>("0 đ");
    private final MutableLiveData<Address> deliveryAddress = new MutableLiveData<>();
    private final MutableLiveData<String> paymentMethod = new MutableLiveData<>("Tiền mặt khi nhận hàng");
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> checkoutSuccessful = new MutableLiveData<>(false);
    private final MutableLiveData<String> orderId = new MutableLiveData<>();
    private final MutableLiveData<String> deliveryPhoneNumber = new MutableLiveData<>();
    private String currentUserId;

    public CheckoutViewModel(Context context) {
        android.util.Log.d("CheckoutViewModel", "CheckoutViewModel constructor called");
        
        preferencesHelper = new SharedPreferencesHelper(context);
        customerRepository = new CustomerRepository(context);
        identityRepository = new IdentityRepository(context, new com.example.clothingshop.domain.service.AuthService(context));
        currentUserId = preferencesHelper.getCurrentUserId();
        CartRepository cartRepository = new CartRepository(context);
        OrderRepository orderRepository = new OrderRepository(context);
        VariantRepository variantRepository = new VariantRepository(context);
        
        // Đảm bảo có cả ColorRepository và SizeRepository để tránh NullPointerException
        com.example.clothingshop.data.repository.ColorRepository colorRepository = 
                new com.example.clothingshop.data.repository.ColorRepository(context);
        com.example.clothingshop.data.repository.SizeRepository sizeRepository = 
                new com.example.clothingshop.data.repository.SizeRepository(context);
        
        getCartItemsUseCase = new GetCartItemsUseCase(
                cartRepository, colorRepository, sizeRepository);
        calculateCartTotalUseCase = new CalculateCartTotalUseCase(cartRepository);
        checkoutUseCase = new CheckoutUseCase(
                cartRepository, orderRepository, customerRepository, variantRepository);
        
        // Đảm bảo dữ liệu giỏ hàng đã được lưu
        String userId = preferencesHelper.getCurrentUserId();
        cartRepository.ensureCartPersistence(userId);
        
        android.util.Log.d("CheckoutViewModel", "Loading customer address for userId: " + userId);
        
        // Load địa chỉ giao hàng mặc định từ tài khoản người dùng
        loadCustomerAddress();
        fetchDefaultPhoneNumber();
    }
    
    public void loadCartItems() {
        isLoading.setValue(true);
        String userId = preferencesHelper.getCurrentUserId();
        
        android.util.Log.d("CheckoutViewModel", "loadCartItems - userId: " + userId);
        
        getCartItemsUseCase.execute(userId, new GetCartItemsUseCase.UseCaseCallback<List<CartItem>>() {
            @Override
            public void onSuccess(List<CartItem> result) {
                android.util.Log.d("CheckoutViewModel", "loadCartItems SUCCESS - items count: " + (result != null ? result.size() : 0));
                
                if (result != null) {
                    for (CartItem item : result) {
                        android.util.Log.d("CheckoutViewModel", "Loaded cart item: " + item.getId() + " - " + item.getProductName());
                    }
                }
                
                cartItems.postValue(result);
                calculateTotal();
                isLoading.postValue(false);
            }

            @Override
            public void onError(String message) {
                android.util.Log.e("CheckoutViewModel", "loadCartItems ERROR: " + message);
                errorMessage.postValue(message);
                isLoading.postValue(false);
            }
        });
    }
    
    private void loadCustomerAddress() {
        String userId = preferencesHelper.getCurrentUserId();
        if (userId == null || userId.isEmpty()) {
            return;
        }
        
        isLoading.setValue(true);
        customerRepository.getCustomerById(userId, new RepositoryCallback<Customer>() {
            @Override
            public void onSuccess(Customer customer) {
                if (customer != null) {
                    deliveryAddress.postValue(customer.getAddress());
                }
                isLoading.postValue(false);
            }

            @Override
            public void onError(String message) {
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
    
    public void setDeliveryAddress(Address address) {
        this.deliveryAddress.setValue(address);
    }
    
    public void setPaymentMethod(String method) {
        this.paymentMethod.setValue(method);
    }
    
    private void fetchDefaultPhoneNumber() {
        customerRepository.getCustomerById(currentUserId, new com.example.clothingshop.data.repository.RepositoryCallback<com.example.clothingshop.domain.model.Customer>() {
            @Override
            public void onSuccess(com.example.clothingshop.domain.model.Customer customer) {
                if (customer != null && customer.getIdentityId() != null) {
                    identityRepository.getIdentityById(customer.getIdentityId(), new com.example.clothingshop.data.repository.RepositoryCallback<com.example.clothingshop.domain.model.Identity>() {
                        @Override
                        public void onSuccess(com.example.clothingshop.domain.model.Identity identity) {
                            if (identity != null && identity.getPhoneNumber() != null && !identity.getPhoneNumber().isEmpty()) {
                                deliveryPhoneNumber.postValue(identity.getPhoneNumber());
                            }
                        }
                        @Override
                        public void onError(String message) { }
                    });
                }
            }
            @Override
            public void onError(String message) { }
        });
    }
    
    public void setDeliveryPhoneNumber(String phone) {
        deliveryPhoneNumber.setValue(phone);
    }
    
    public LiveData<String> getDeliveryPhoneNumber() {
        return deliveryPhoneNumber;
    }
    
    public boolean isPhoneNumberValid() {
        String phone = deliveryPhoneNumber.getValue();
        return phone != null && !phone.trim().isEmpty();
    }
    
    public void placeOrder() {
        if (!isPhoneNumberValid()) {
            errorMessage.setValue("Vui lòng nhập số điện thoại người nhận");
            return;
        }
        if (deliveryAddress.getValue() == null) {
            errorMessage.setValue("Vui lòng chọn địa chỉ giao hàng");
            return;
        }
        String userId = preferencesHelper.getCurrentUserId();
        if (userId == null || userId.isEmpty()) {
            errorMessage.setValue("Vui lòng đăng nhập để đặt hàng");
            return;
        }
        isLoading.setValue(true);
        checkoutUseCase.execute(userId, paymentMethod.getValue(), deliveryPhoneNumber.getValue(), deliveryAddress.getValue(),
                new CheckoutUseCase.UseCaseCallback<String>() {
            @Override
            public void onSuccess(String result) {
                orderId.postValue(result);
                checkoutSuccessful.postValue(true);
                isLoading.postValue(false);
            }

            @Override
            public void onError(String message) {
                errorMessage.postValue(message);
                isLoading.postValue(false);
            }
        });
    }
    
    // Interface for callback with ZaloPay order creation
    public interface OrderCreationCallback {
        void onResult(OrderCreationResult result);
    }
    
    // Result class for ZaloPay order creation
    public static class OrderCreationResult {
        private final boolean success;
        private final String message;
        private final String data;
        
        private OrderCreationResult(boolean success, String message, String data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }
        
        public static OrderCreationResult success(String orderId) {
            return new OrderCreationResult(true, "", orderId);
        }
        
        public static OrderCreationResult failure(String message) {
            return new OrderCreationResult(false, message, null);
        }
        
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public String getData() { return data; }
    }
    
    // Create order but do not complete checkout (for ZaloPay)
    public void placeOrderWithoutCheckout(OrderCreationCallback callback) {
        if (!isPhoneNumberValid()) {
            callback.onResult(OrderCreationResult.failure("Vui lòng nhập số điện thoại người nhận"));
            return;
        }
        if (deliveryAddress.getValue() == null) {
            callback.onResult(OrderCreationResult.failure("Vui lòng chọn địa chỉ giao hàng"));
            return;
        }
        String userId = preferencesHelper.getCurrentUserId();
        if (userId == null || userId.isEmpty()) {
            callback.onResult(OrderCreationResult.failure("Vui lòng đăng nhập để đặt hàng"));
            return;
        }
        
        // Use "Thanh toán ZaloPay" as payment method
        checkoutUseCase.execute(userId, "Thanh toán ZaloPay", deliveryPhoneNumber.getValue(), deliveryAddress.getValue(),
                new CheckoutUseCase.UseCaseCallback<String>() {
            @Override
            public void onSuccess(String result) {
                orderId.postValue(result);
                callback.onResult(OrderCreationResult.success(result));
            }

            @Override
            public void onError(String message) {
                callback.onResult(OrderCreationResult.failure(message));
            }
        });
    }

    // Additional method to support ZaloPay payment
    public void setLoading(boolean isLoading) {
        this.isLoading.postValue(isLoading);
    }
    
    // Getter methods
    public LiveData<List<CartItem>> getCartItems() {
        return cartItems;
    }
    
    public LiveData<String> getTotalPrice() {
        return totalPrice;
    }
    
    public LiveData<Address> getDeliveryAddress() {
        return deliveryAddress;
    }
    
    public LiveData<String> getPaymentMethod() {
        return paymentMethod;
    }
    
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }
    
    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }
    
    public LiveData<Boolean> getCheckoutSuccessful() {
        return checkoutSuccessful;
    }
    
    public LiveData<String> getOrderId() {
        return orderId;
    }
    
    public static class Factory implements ViewModelProvider.Factory {
        private final Context context;
        
        public Factory(Context context) {
            this.context = context.getApplicationContext();
        }
        
        @NonNull
        @Override
        @SuppressWarnings("unchecked")
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (modelClass.isAssignableFrom(CheckoutViewModel.class)) {
                return (T) new CheckoutViewModel(context);
            }
            throw new IllegalArgumentException("Unknown ViewModel class");
        }
    }
} 