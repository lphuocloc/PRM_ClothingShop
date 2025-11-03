package com.example.clothingshop.ui.customer.order.history;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.data.local.SharedPreferencesHelper;
import com.example.clothingshop.data.repository.OrderRepository;
import com.example.clothingshop.domain.model.Order;
import com.example.clothingshop.domain.usecase.order.customer.GetCustomerOrdersUseCase;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CustomerOrderViewModel extends ViewModel {
    private final SharedPreferencesHelper preferencesHelper;
    private final GetCustomerOrdersUseCase getCustomerOrdersUseCase;
    
    private final MutableLiveData<List<Order>> orders = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<String> currentFilter = new MutableLiveData<>("Tất cả");

    public CustomerOrderViewModel(Context context) {
        preferencesHelper = new SharedPreferencesHelper(context);
        OrderRepository orderRepository = new OrderRepository(context);
        getCustomerOrdersUseCase = new GetCustomerOrdersUseCase(orderRepository);
    }

    public void loadOrders() {
        isLoading.setValue(true);
        String userId = preferencesHelper.getCurrentUserId();
        
        if (userId == null || userId.isEmpty()) {
            errorMessage.setValue("Vui lòng đăng nhập để xem đơn hàng");
            isLoading.setValue(false);
            return;
        }
        
        getCustomerOrdersUseCase.execute(userId, new GetCustomerOrdersUseCase.UseCaseCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> result) {
                orders.postValue(result);
                isLoading.postValue(false);
            }

            @Override
            public void onError(String message) {
                errorMessage.postValue(message);
                isLoading.postValue(false);
            }
        });
    }
    
    public void filterOrdersByStatus(String status) {
        isLoading.setValue(true);
        String userId = preferencesHelper.getCurrentUserId();
        currentFilter.setValue(status);
        
        if ("Tất cả".equals(status)) {
            loadOrders();
            return;
        }
        
        // Ánh xạ từ tên hiển thị sang giá trị lưu trong DB
        String dbStatus;
        switch (status) {
            case "Đang xử lý":
                dbStatus = "Processing";
                break;
            case "Đang giao hàng":
                dbStatus = "Shipped";
                break;
            case "Hoàn thành":
                dbStatus = "Completed";
                break;
            case "Đã hủy":
                dbStatus = "Cancelled";
                break;
            default:
                dbStatus = "Pending";
                break;
        }
        
        getCustomerOrdersUseCase.executeWithFilter(userId, dbStatus, 
                new GetCustomerOrdersUseCase.UseCaseCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> result) {
                orders.postValue(result);
                isLoading.postValue(false);
            }

            @Override
            public void onError(String message) {
                errorMessage.postValue(message);
                isLoading.postValue(false);
            }
        });
    }
    
    public void filterOrdersByDateRange(Date startDate, Date endDate) {
        isLoading.setValue(true);
        String userId = preferencesHelper.getCurrentUserId();
        
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        String dateRange = sdf.format(startDate) + " - " + sdf.format(endDate);
        currentFilter.setValue(dateRange);
        
        getCustomerOrdersUseCase.executeWithDateRange(userId, startDate, endDate, 
                new GetCustomerOrdersUseCase.UseCaseCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> result) {
                orders.postValue(result);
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
    
    // Getter methods
    public LiveData<List<Order>> getOrders() {
        return orders;
    }
    
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }
    
    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }
    
    public LiveData<String> getCurrentFilter() {
        return currentFilter;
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
            if (modelClass.isAssignableFrom(CustomerOrderViewModel.class)) {
                return (T) new CustomerOrderViewModel(context);
            }
            throw new IllegalArgumentException("Unknown ViewModel class");
        }
    }
} 