package com.example.clothingshop.ui.employee.invoice.create;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.clothingshop.data.repository.InvoiceRepository;
import com.example.clothingshop.data.repository.OrderRepository;
import com.example.clothingshop.domain.usecase.invoice.employee.CreateInvoiceUseCase;

/**
 * ViewModel tạo hóa đơn cho nhân viên.
 */
public class InvoiceCreateViewModel extends AndroidViewModel {

    private final CreateInvoiceUseCase createInvoiceUseCase;

    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<String> successInvoiceId = new MutableLiveData<>();

    public InvoiceCreateViewModel(@NonNull Application application) {
        super(application);
        OrderRepository orderRepo = new OrderRepository(application);
        InvoiceRepository invoiceRepo = new InvoiceRepository(application);
        createInvoiceUseCase = new CreateInvoiceUseCase(orderRepo, invoiceRepo);
    }

    public void createInvoice(String orderId) {
        isLoading.setValue(true);
        createInvoiceUseCase.execute(orderId, new CreateInvoiceUseCase.UseCaseCallback<String>() {
            @Override public void onSuccess(String invoiceId) {
                successInvoiceId.postValue(invoiceId);
                isLoading.postValue(false);
            }
            @Override public void onError(String message) {
                errorMessage.postValue(message);
                isLoading.postValue(false);
            }
        });
    }

    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<String> getSuccessInvoiceId() { return successInvoiceId; }
} 