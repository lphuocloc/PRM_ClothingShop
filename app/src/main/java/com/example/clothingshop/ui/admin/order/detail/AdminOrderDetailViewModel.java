package com.example.clothingshop.ui.admin.order.detail;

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
import com.example.clothingshop.domain.usecase.order.admin.AdminUpdateOrderStatusUseCase;
import com.example.clothingshop.domain.usecase.order.admin.DeleteOrderUseCase;
import com.example.clothingshop.domain.usecase.order.customer.GetOrderDetailsUseCase;
import com.example.clothingshop.ui.common.viewmodel.BaseViewModel;

import java.util.List;

public class AdminOrderDetailViewModel extends BaseViewModel {

    private final GetOrderDetailsUseCase getOrderDetailsUseCase;
    private final AdminUpdateOrderStatusUseCase updateOrderStatusUseCase;
    private final DeleteOrderUseCase deleteOrderUseCase;

    private final MutableLiveData<Order> order = new MutableLiveData<>();
    private final MutableLiveData<List<OrderItem>> items = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> updateSuccess = new MutableLiveData<>();

    public AdminOrderDetailViewModel(@NonNull Application application){
        super(application);
        OrderRepository orderRepo = new OrderRepository(application);
        getOrderDetailsUseCase = new GetOrderDetailsUseCase(orderRepo, new VariantRepository(application), new ProductRepository(application));
        updateOrderStatusUseCase = new AdminUpdateOrderStatusUseCase(orderRepo);
        deleteOrderUseCase = new DeleteOrderUseCase(orderRepo);
    }

    public void loadOrder(String id){ updateLiveData(isLoading,true);
        getOrderDetailsUseCase.executeWithoutVerification(id, new GetOrderDetailsUseCase.UseCaseCallback<OrderWithItems>() {
            @Override public void onSuccess(OrderWithItems result) {
                updateLiveData(isLoading,false);
                if(result!=null){ updateLiveData(order,result.order); updateLiveData(items,result.items); }
            }
            @Override public void onError(String message) { updateLiveData(isLoading,false); updateLiveData(errorMessage,message); }
        }); }

    public void updateStatus(String id,String newStatus){ updateLiveData(isLoading,true);
        updateOrderStatusUseCase.execute(id, newStatus, new AdminUpdateOrderStatusUseCase.UseCaseCallback<Void>() {
            @Override public void onSuccess(Void result) { updateLiveData(isLoading,false); updateLiveData(updateSuccess,true); }
            @Override public void onError(String message) { updateLiveData(isLoading,false); updateLiveData(errorMessage,message);} }); }

    public LiveData<Order> getOrder(){ return order; }
    public LiveData<List<OrderItem>> getItems(){ return items; }
    public LiveData<Boolean> getIsLoading(){ return isLoading; }
    public LiveData<String> getErrorMessage(){ return errorMessage; }
    public LiveData<Boolean> getUpdateSuccess(){ return updateSuccess; }
} 