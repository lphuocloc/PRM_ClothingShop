package com.example.clothingshop.ui.admin.main;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.clothingshop.data.repository.AdminRepository;
import com.example.clothingshop.data.repository.OrderRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Admin;
import com.example.clothingshop.domain.model.Order;
import com.example.clothingshop.domain.usecase.order.admin.GetOrderReportUseCase;
import com.example.clothingshop.ui.common.viewmodel.BaseViewModel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class AdminDashboardViewModel extends BaseViewModel {

    private final GetOrderReportUseCase orderReportUseCase;
    private final OrderRepository orderRepository;
    private final AdminRepository adminRepository;

    private final MutableLiveData<Integer> totalOrders = new MutableLiveData<>();
    private final MutableLiveData<BigDecimal> totalRevenue = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<List<Order>> recentOrders = new MutableLiveData<>();
    private final MutableLiveData<Admin> admin = new MutableLiveData<>();

    public AdminDashboardViewModel(@NonNull Application application) {
        super(application);
        orderRepository = new OrderRepository(application);
        adminRepository = new AdminRepository(application);
        orderReportUseCase = new GetOrderReportUseCase(orderRepository);
    }

    public void loadReport() {
        updateLiveData(isLoading, true);
        orderReportUseCase.executeForCurrentMonth(new GetOrderReportUseCase.UseCaseCallback<GetOrderReportUseCase.OrderReport>() {
            @Override
            public void onSuccess(GetOrderReportUseCase.OrderReport result) {
                updateLiveData(totalOrders, result.getTotalOrders());
                updateLiveData(totalRevenue, result.getTotalRevenue());
                updateLiveData(isLoading, false);
                loadRecentOrders();
            }

            @Override
            public void onError(String message) {
                updateLiveData(errorMessage, message);
                updateLiveData(isLoading, false);
            }
        });
    }
    
    public void loadRecentOrders() {
        orderRepository.getAllOrders(new RepositoryCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> result) {
                // Giới hạn chỉ lấy 5 đơn hàng gần đây nhất
                List<Order> limitedOrders = new ArrayList<>();
                int count = Math.min(5, result.size());
                for (int i = 0; i < count; i++) {
                    limitedOrders.add(result.get(i));
                }
                updateLiveData(recentOrders, limitedOrders);
            }

            @Override
            public void onError(String message) {
                updateLiveData(errorMessage, message);
            }
        });
    }
    
    public void loadAdminInfo() {
        adminRepository.getCurrentAdmin(new RepositoryCallback<Admin>() {
            @Override
            public void onSuccess(Admin result) {
                updateLiveData(admin, result);
            }

            @Override
            public void onError(String message) {
                updateLiveData(errorMessage, message);
            }
        });
    }

    public LiveData<Integer> getTotalOrders() { return totalOrders; }
    public LiveData<BigDecimal> getTotalRevenue() { return totalRevenue; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<List<Order>> getRecentOrders() { return recentOrders; }
    public LiveData<Admin> getAdmin() { return admin; }
} 