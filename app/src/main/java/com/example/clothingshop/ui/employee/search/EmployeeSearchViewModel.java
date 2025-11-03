package com.example.clothingshop.ui.employee.search;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.clothingshop.data.repository.OrderRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Order;
import com.example.clothingshop.domain.usecase.order.employee.SearchOrdersByPhoneUseCase;
import com.example.clothingshop.ui.common.viewmodel.BaseViewModel;

import java.util.Collections;
import java.util.List;

public class EmployeeSearchViewModel extends BaseViewModel {

    private final OrderRepository orderRepository;
    private final SearchOrdersByPhoneUseCase searchByPhoneUseCase;

    private final MutableLiveData<List<Order>> orders = new MutableLiveData<>(Collections.emptyList());
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();

    public EmployeeSearchViewModel(@NonNull Application application) {
        super(application);
        orderRepository = new OrderRepository(application);
        searchByPhoneUseCase = new SearchOrdersByPhoneUseCase(orderRepository);
    }

    public void search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            updateLiveData(error, "Vui lòng nhập từ khóa");
            return;
        }
        updateLiveData(loading, true);
        String kw = keyword.trim();

        // Nếu toàn số -> tìm theo phone, nếu không -> tìm theo ID
        if (kw.matches("[0-9+]+")) {
            searchByPhoneUseCase.execute(kw, new SearchOrdersByPhoneUseCase.UseCaseCallback<List<Order>>() {
                @Override public void onSuccess(List<Order> result) { updateLiveData(orders, result); updateLiveData(loading,false);} @Override public void onError(String message) { updateLiveData(error,message); updateLiveData(loading,false);} });
        } else {
            orderRepository.getOrderById(kw, new RepositoryCallback<Order>() {
                @Override public void onSuccess(Order order) { java.util.List<Order> list = order!=null ? java.util.Collections.singletonList(order): java.util.Collections.emptyList(); updateLiveData(orders,list); updateLiveData(loading,false);} @Override public void onError(String message) { updateLiveData(error,message); updateLiveData(loading,false);} });
        }
    }

    public LiveData<List<Order>> getOrders() { return orders; }
    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<String> getError() { return error; }
} 