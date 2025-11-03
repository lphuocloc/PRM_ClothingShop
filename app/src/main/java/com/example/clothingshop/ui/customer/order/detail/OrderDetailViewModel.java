package com.example.clothingshop.ui.customer.order.detail;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.data.local.SharedPreferencesHelper;
import com.example.clothingshop.data.repository.OrderRepository;
import com.example.clothingshop.data.repository.ProductRepository;
import com.example.clothingshop.data.repository.VariantRepository;
import com.example.clothingshop.domain.model.OrderItem;
import com.example.clothingshop.domain.model.OrderWithItems;
import com.example.clothingshop.domain.usecase.order.customer.GetOrderDetailsUseCase;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class OrderDetailViewModel extends ViewModel {
    private final SharedPreferencesHelper preferencesHelper;
    private final GetOrderDetailsUseCase getOrderDetailsUseCase;
    
    private final MutableLiveData<OrderWithItems> orderWithItems = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public OrderDetailViewModel(Context context) {
        preferencesHelper = new SharedPreferencesHelper(context);
        OrderRepository orderRepository = new OrderRepository(context);
        VariantRepository variantRepository = new VariantRepository(context);
        ProductRepository productRepository = new ProductRepository(context);
        
        getOrderDetailsUseCase = new GetOrderDetailsUseCase(
                orderRepository, variantRepository, productRepository);
    }

    public void loadOrderDetails(String orderId) {
        isLoading.setValue(true);
        String userId = preferencesHelper.getCurrentUserId();
        
        getOrderDetailsUseCase.execute(orderId, userId, new GetOrderDetailsUseCase.UseCaseCallback<OrderWithItems>() {
            @Override
            public void onSuccess(OrderWithItems result) {
                orderWithItems.postValue(result);
                isLoading.postValue(false);
            }

            @Override
            public void onError(String message) {
                errorMessage.postValue(message);
                isLoading.postValue(false);
            }
        });
    }
    
    // Chuyển đổi trạng thái đơn hàng từ tiếng Anh sang tiếng Việt
    public String getLocalizedStatus(String status) {
        if (status == null) return "Chờ xử lý";
        
        switch (status) {
            case "Processing":
                return "Đang xử lý";
            case "Shipped":
                return "Đang giao hàng";
            case "Completed":
                return "Hoàn thành";
            case "Cancelled":
                return "Đã hủy";
            case "Pending":
            default:
                return "Chờ xử lý";
        }
    }
    
    // Format ngày đặt hàng
    public String formatOrderDate() {
        if (orderWithItems.getValue() != null && 
                orderWithItems.getValue().order != null && 
                orderWithItems.getValue().order.getOrderDate() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            return sdf.format(orderWithItems.getValue().order.getOrderDate());
        }
        return "N/A";
    }
    
    // Format tổng tiền
    public String formatTotalAmount() {
        if (orderWithItems.getValue() != null && 
                orderWithItems.getValue().order != null && 
                orderWithItems.getValue().order.getTotalAmount() != null) {
            return String.format(Locale.getDefault(), "%,.0f %s", 
                    orderWithItems.getValue().order.getTotalAmount().getAmount(),
                    orderWithItems.getValue().order.getTotalAmount().getCurrency());
        }
        return "0 đ";
    }
    
    // Lấy tên sản phẩm từ OrderItem
    public String getProductName(OrderItem item) {
        if (item.getProduct() != null) {
            return item.getProduct().getName();
        }
        return "Sản phẩm không xác định";
    }
    
    // Lấy thông tin biến thể (màu sắc, kích cỡ)
    public String getVariantInfo(OrderItem item) {
        if (item.getVariant() != null) {
            String colorName = item.getVariant().getColorName();
            String sizeName = item.getVariant().getSizeName();
            return colorName + ", " + sizeName;
        }
        return "";
    }
    
    // Lấy URL hình ảnh sản phẩm
    public String getProductImageUrl(OrderItem item) {
        if (item.getVariant() != null && item.getVariant().getImageUrl() != null) {
            return item.getVariant().getImageUrl();
        } else if (item.getProduct() != null && item.getProduct().getImageUrl() != null) {
            return item.getProduct().getImageUrl();
        }
        return "";
    }
    
    // Getter methods
    public LiveData<OrderWithItems> getOrderWithItems() {
        return orderWithItems;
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
            if (modelClass.isAssignableFrom(OrderDetailViewModel.class)) {
                return (T) new OrderDetailViewModel(context);
            }
            throw new IllegalArgumentException("Unknown ViewModel class");
        }
    }
} 