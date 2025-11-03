package com.example.clothingshop.ui.employee.order.search;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.clothingshop.data.repository.OrderRepository;
import com.example.clothingshop.domain.model.Order;
import com.example.clothingshop.domain.usecase.order.employee.SearchOrdersByDateUseCase;
import com.example.clothingshop.domain.usecase.order.employee.SearchOrdersByPhoneUseCase;

import java.util.Date;
import java.util.List;

/**
 * ViewModel phục vụ tìm kiếm đơn hàng cho nhân viên
 */
public class OrderSearchViewModel extends AndroidViewModel {

    private final SearchOrdersByPhoneUseCase searchByPhoneUseCase;
    private final SearchOrdersByDateUseCase searchByDateUseCase;

    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<List<Order>> orders = new MutableLiveData<>();

    public OrderSearchViewModel(@NonNull Application application) {
        super(application);
        OrderRepository orderRepository = new OrderRepository(application);
        searchByPhoneUseCase = new SearchOrdersByPhoneUseCase(orderRepository);
        searchByDateUseCase = new SearchOrdersByDateUseCase(orderRepository);
    }

    public void searchByPhone(String phone) {
        isLoading.setValue(true);
        searchByPhoneUseCase.execute(phone, new SearchOrdersByPhoneUseCase.UseCaseCallback<List<Order>>() {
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

    public void searchByDate(Date date) {
        isLoading.setValue(true);
        searchByDateUseCase.executeForSingleDay(date, new SearchOrdersByDateUseCase.UseCaseCallback<List<Order>>() {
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

    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<List<Order>> getOrders() { return orders; }
} 