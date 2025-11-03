package com.example.clothingshop.ui.employee.invoice.detail;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.clothingshop.data.repository.InvoiceRepository;
import com.example.clothingshop.data.repository.OrderRepository;
import com.example.clothingshop.data.repository.ProductRepository;
import com.example.clothingshop.data.repository.VariantRepository;
import com.example.clothingshop.domain.usecase.invoice.employee.GetInvoiceDetailsUseCase;
import com.example.clothingshop.domain.usecase.invoice.employee.GetInvoiceDetailsUseCase.InvoiceDetailsResult;

/**
 * ViewModel chi tiết hóa đơn.
 */
public class InvoiceDetailViewModel extends AndroidViewModel {

    private final GetInvoiceDetailsUseCase getInvoiceDetailsUseCase;

    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<InvoiceDetailsResult> details = new MutableLiveData<>();

    public InvoiceDetailViewModel(@NonNull Application application) {
        super(application);
        InvoiceRepository invoiceRepo = new InvoiceRepository(application);
        OrderRepository orderRepo = new OrderRepository(application);
        VariantRepository variantRepo = new VariantRepository(application);
        ProductRepository productRepo = new ProductRepository(application);
        getInvoiceDetailsUseCase = new GetInvoiceDetailsUseCase(invoiceRepo, orderRepo, variantRepo, productRepo);
    }

    public void loadInvoice(String invoiceId) {
        isLoading.setValue(true);
        getInvoiceDetailsUseCase.execute(invoiceId, new GetInvoiceDetailsUseCase.UseCaseCallback<InvoiceDetailsResult>() {
            @Override public void onSuccess(InvoiceDetailsResult result) {
                details.postValue(result);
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
    public LiveData<InvoiceDetailsResult> getDetails() { return details; }
} 