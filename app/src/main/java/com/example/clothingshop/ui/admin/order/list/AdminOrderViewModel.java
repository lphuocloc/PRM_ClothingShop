package com.example.clothingshop.ui.admin.order.list;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.clothingshop.data.repository.OrderRepository;
import com.example.clothingshop.domain.model.Order;
import com.example.clothingshop.domain.usecase.order.admin.DeleteOrderUseCase;
import com.example.clothingshop.domain.usecase.order.employee.GetAllOrdersUseCase;
import com.example.clothingshop.ui.common.viewmodel.BaseViewModel;

import java.util.List;

public class AdminOrderViewModel extends BaseViewModel {

    private final GetAllOrdersUseCase getAllOrdersUseCase;
    private final DeleteOrderUseCase deleteOrderUseCase;

    private final MutableLiveData<List<Order>> orders = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public AdminOrderViewModel(@NonNull Application application) {
        super(application);
        OrderRepository repo = new OrderRepository(application);
        getAllOrdersUseCase = new GetAllOrdersUseCase(repo);
        deleteOrderUseCase = new DeleteOrderUseCase(repo);
        loadOrders();
    }

    public void loadOrders(){ updateLiveData(isLoading,true);
        getAllOrdersUseCase.execute(new GetAllOrdersUseCase.UseCaseCallback<List<Order>>() {
            @Override public void onSuccess(List<Order> result) { updateLiveData(orders,result); updateLiveData(isLoading,false);}            @Override public void onError(String message) { updateLiveData(errorMessage,message); updateLiveData(isLoading,false);}        }); }

    public void deleteOrder(String id){ updateLiveData(isLoading,true);
        deleteOrderUseCase.execute(id, new DeleteOrderUseCase.UseCaseCallback<Void>() {
            @Override public void onSuccess(Void result) { loadOrders(); }
            @Override public void onError(String message) { updateLiveData(errorMessage,message); updateLiveData(isLoading,false);}        }); }

    public LiveData<List<Order>> getOrders(){ return orders; }
    public LiveData<Boolean> getIsLoading(){ return isLoading; }
    public LiveData<String> getErrorMessage(){ return errorMessage; }
} 