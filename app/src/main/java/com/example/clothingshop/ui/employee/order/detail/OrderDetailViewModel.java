package com.example.clothingshop.ui.employee.order.detail;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.clothingshop.data.repository.OrderRepository;
import com.example.clothingshop.data.repository.ProductRepository;
import com.example.clothingshop.data.repository.VariantRepository;
import com.example.clothingshop.domain.model.Order;
import com.example.clothingshop.domain.model.OrderItem;
import com.example.clothingshop.domain.model.OrderWithItems;
import com.example.clothingshop.domain.usecase.order.customer.GetOrderDetailsUseCase;
import com.example.clothingshop.ui.common.viewmodel.BaseViewModel;

import java.util.ArrayList;
import java.util.List;

public class OrderDetailViewModel extends BaseViewModel {
    
    private final GetOrderDetailsUseCase getOrderDetailsUseCase;
    
    private final MutableLiveData<Order> order = new MutableLiveData<>();
    private final MutableLiveData<List<OrderItem>> orderItems = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    
    public OrderDetailViewModel(@NonNull Application application) {
        super(application);
        // Khởi tạo repository & use-case để lấy đầy đủ thông tin item
        OrderRepository orderRepository = new OrderRepository(application);
        VariantRepository variantRepository = new VariantRepository(application);
        ProductRepository productRepository = new ProductRepository(application);

        getOrderDetailsUseCase = new GetOrderDetailsUseCase(orderRepository, variantRepository, productRepository);
    }
    
    /**
     * Tải thông tin chi tiết đơn hàng
     * @param orderId ID của đơn hàng cần tải
     */
    public void loadOrderDetails(String orderId) {
        if (orderId == null || orderId.isEmpty()) {
            updateLiveData(errorMessage, "ID đơn hàng không hợp lệ");
            return;
        }
        
        updateLiveData(isLoading, true);
        
        // Sử dụng use-case lấy chi tiết đơn hàng (không kiểm tra quyền sở hữu)
        getOrderDetailsUseCase.executeWithoutVerification(orderId, new GetOrderDetailsUseCase.UseCaseCallback<OrderWithItems>() {
            @Override
            public void onSuccess(OrderWithItems result) {
                if (result == null) {
                    updateLiveData(errorMessage, "Không tìm thấy đơn hàng");
                } else {
                    updateLiveData(order, result.order);
                    updateLiveData(orderItems, result.items);
                }
                updateLiveData(isLoading, false);
            }

            @Override
            public void onError(String message) {
                updateLiveData(errorMessage, message);
                updateLiveData(isLoading, false);
            }
        });
    }
    
    // Getters cho LiveData
    public LiveData<Order> getOrder() {
        return order;
    }
    
    public LiveData<List<OrderItem>> getOrderItems() {
        return orderItems;
    }
    
    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }
    
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }
} 