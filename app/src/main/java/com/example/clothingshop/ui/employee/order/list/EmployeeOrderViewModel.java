package com.example.clothingshop.ui.employee.order.list;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.clothingshop.data.repository.OrderRepository;
import com.example.clothingshop.domain.model.Order;
import com.example.clothingshop.domain.usecase.order.employee.GetAllOrdersUseCase;
import com.example.clothingshop.domain.usecase.order.employee.SearchOrdersByDateUseCase;
import com.example.clothingshop.domain.usecase.order.employee.SearchOrdersByPhoneUseCase;
import com.example.clothingshop.domain.usecase.order.employee.UpdateOrderStatusUseCase;
import com.example.clothingshop.ui.common.viewmodel.BaseViewModel;

import java.util.Date;
import java.util.List;

/**
 * ViewModel cho màn hình quản lý đơn hàng của nhân viên
 */
public class EmployeeOrderViewModel extends BaseViewModel {
    
    private final GetAllOrdersUseCase getAllOrdersUseCase;
    private final SearchOrdersByPhoneUseCase searchOrdersByPhoneUseCase;
    private final SearchOrdersByDateUseCase searchOrdersByDateUseCase;
    private final UpdateOrderStatusUseCase updateOrderStatusUseCase;
    
    private final MutableLiveData<List<Order>> orders = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    
    public EmployeeOrderViewModel(@NonNull Application application) {
        super(application);
        
        // Khởi tạo repository và usecase
        OrderRepository orderRepository = new OrderRepository(application);
        getAllOrdersUseCase = new GetAllOrdersUseCase(orderRepository);
        searchOrdersByPhoneUseCase = new SearchOrdersByPhoneUseCase(orderRepository);
        searchOrdersByDateUseCase = new SearchOrdersByDateUseCase(orderRepository);
        updateOrderStatusUseCase = new UpdateOrderStatusUseCase(orderRepository);
        
        // Tải tất cả đơn hàng khi khởi tạo ViewModel
        loadAllOrders();
    }
    
    /**
     * Tải tất cả đơn hàng
     */
    public void loadAllOrders() {
        updateLiveData(isLoading, true);
        
        getAllOrdersUseCase.execute(new GetAllOrdersUseCase.UseCaseCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> result) {
                updateLiveData(orders, result);
                updateLiveData(isLoading, false);
            }
            
            @Override
            public void onError(String message) {
                updateLiveData(errorMessage, message);
                updateLiveData(isLoading, false);
            }
        });
    }
    
    /**
     * Tải đơn hàng theo trạng thái
     * @param status Trạng thái đơn hàng
     */
    public void loadOrdersByStatus(String status) {
        updateLiveData(isLoading, true);
        
        getAllOrdersUseCase.executeWithStatus(status, new GetAllOrdersUseCase.UseCaseCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> result) {
                updateLiveData(orders, result);
                updateLiveData(isLoading, false);
            }
            
            @Override
            public void onError(String message) {
                updateLiveData(errorMessage, message);
                updateLiveData(isLoading, false);
            }
        });
    }
    
    /**
     * Tìm kiếm đơn hàng theo số điện thoại
     * @param phone Số điện thoại cần tìm
     */
    public void searchOrdersByPhone(String phone) {
        updateLiveData(isLoading, true);
        
        searchOrdersByPhoneUseCase.execute(phone, new SearchOrdersByPhoneUseCase.UseCaseCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> result) {
                updateLiveData(orders, result);
                updateLiveData(isLoading, false);
            }
            
            @Override
            public void onError(String message) {
                updateLiveData(errorMessage, message);
                updateLiveData(isLoading, false);
            }
        });
    }
    
    /**
     * Tìm kiếm đơn hàng theo ngày
     * @param date Ngày cần tìm
     */
    public void searchOrdersByDate(Date date) {
        updateLiveData(isLoading, true);
        
        searchOrdersByDateUseCase.executeForSingleDay(date, new SearchOrdersByDateUseCase.UseCaseCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> result) {
                updateLiveData(orders, result);
                updateLiveData(isLoading, false);
            }
            
            @Override
            public void onError(String message) {
                updateLiveData(errorMessage, message);
                updateLiveData(isLoading, false);
            }
        });
    }
    
    /**
     * Tìm kiếm đơn hàng trong khoảng thời gian
     * @param startDate Ngày bắt đầu
     * @param endDate Ngày kết thúc
     */
    public void searchOrdersByDateRange(Date startDate, Date endDate) {
        updateLiveData(isLoading, true);
        
        searchOrdersByDateUseCase.execute(startDate, endDate, new SearchOrdersByDateUseCase.UseCaseCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> result) {
                updateLiveData(orders, result);
                updateLiveData(isLoading, false);
            }
            
            @Override
            public void onError(String message) {
                updateLiveData(errorMessage, message);
                updateLiveData(isLoading, false);
            }
        });
    }
    
    /**
     * Tìm kiếm đơn hàng trong 7 ngày gần đây
     */
    public void searchOrdersLastWeek() {
        updateLiveData(isLoading, true);
        
        searchOrdersByDateUseCase.executeForLastWeek(new SearchOrdersByDateUseCase.UseCaseCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> result) {
                updateLiveData(orders, result);
                updateLiveData(isLoading, false);
            }
            
            @Override
            public void onError(String message) {
                updateLiveData(errorMessage, message);
                updateLiveData(isLoading, false);
            }
        });
    }
    
    /**
     * Tìm kiếm đơn hàng trong 30 ngày gần đây
     */
    public void searchOrdersLastMonth() {
        updateLiveData(isLoading, true);
        
        searchOrdersByDateUseCase.executeForLastMonth(new SearchOrdersByDateUseCase.UseCaseCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> result) {
                updateLiveData(orders, result);
                updateLiveData(isLoading, false);
            }
            
            @Override
            public void onError(String message) {
                updateLiveData(errorMessage, message);
                updateLiveData(isLoading, false);
            }
        });
    }
    
    /**
     * Cập nhật trạng thái đơn hàng
     * @param order Đơn hàng cần cập nhật
     * @param newStatus Trạng thái mới
     */
    public void updateOrderStatus(Order order, String newStatus) {
        if (order == null) {
            updateLiveData(errorMessage, "Đơn hàng không hợp lệ");
            return;
        }
        
        updateLiveData(isLoading, true);
        
        updateOrderStatusUseCase.execute(order.getId(), newStatus, new UpdateOrderStatusUseCase.UseCaseCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                // Tải lại danh sách đơn hàng sau khi cập nhật thành công
                loadAllOrders();
            }
            
            @Override
            public void onError(String message) {
                updateLiveData(errorMessage, "Không thể cập nhật trạng thái đơn hàng: " + message);
                updateLiveData(isLoading, false);
            }
        });
    }
    
    // Getters cho LiveData
    public LiveData<List<Order>> getOrders() {
        return orders;
    }
    
    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }
    
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }
} 