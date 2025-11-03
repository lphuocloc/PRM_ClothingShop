package com.example.clothingshop.ui.admin.invoice.detail;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.clothingshop.data.repository.InvoiceRepository;
import com.example.clothingshop.data.repository.OrderRepository;
import com.example.clothingshop.data.repository.ProductRepository;
import com.example.clothingshop.data.repository.VariantRepository;
import com.example.clothingshop.domain.model.Invoice;
import com.example.clothingshop.domain.model.InvoiceItem;
import com.example.clothingshop.domain.model.InvoiceWithItems;
import com.example.clothingshop.domain.usecase.invoice.employee.GetInvoiceDetailsUseCase;
import com.example.clothingshop.domain.usecase.invoice.employee.UpdatePaymentStatusUseCase;
import com.example.clothingshop.ui.common.viewmodel.BaseViewModel;

import java.util.List;

public class AdminInvoiceDetailViewModel extends BaseViewModel {

    private final GetInvoiceDetailsUseCase getInvoiceDetailsUseCase;
    private final UpdatePaymentStatusUseCase updatePaymentStatusUseCase;

    private final MutableLiveData<Invoice> invoice = new MutableLiveData<>();
    private final MutableLiveData<List<InvoiceItem>> items = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> updateSuccess = new MutableLiveData<>();

    public AdminInvoiceDetailViewModel(@NonNull Application application){
        super(application);
        InvoiceRepository invoiceRepo = new InvoiceRepository(application);
        VariantRepository variantRepo = new VariantRepository(application);
        ProductRepository productRepo = new ProductRepository(application);
        OrderRepository orderRepo = new OrderRepository(application);
        getInvoiceDetailsUseCase = new GetInvoiceDetailsUseCase(invoiceRepo, orderRepo, variantRepo, productRepo);
        updatePaymentStatusUseCase = new UpdatePaymentStatusUseCase(invoiceRepo, orderRepo);
    }

    public void loadInvoice(String id){ updateLiveData(isLoading,true);
        getInvoiceDetailsUseCase.execute(id, new GetInvoiceDetailsUseCase.UseCaseCallback<GetInvoiceDetailsUseCase.InvoiceDetailsResult>() {
            @Override public void onSuccess(GetInvoiceDetailsUseCase.InvoiceDetailsResult result) {
                updateLiveData(isLoading,false);
                if(result!=null){ updateLiveData(invoice, result.getInvoiceWithItems().invoice); updateLiveData(items, result.getInvoiceWithItems().items); }
            }
            @Override public void onError(String message) { updateLiveData(isLoading,false); updateLiveData(errorMessage,message);} }); }

    public void updatePaymentStatus(String invoiceId, String newStatus){ updateLiveData(isLoading,true);
        updatePaymentStatusUseCase.execute(invoiceId, newStatus, null, new UpdatePaymentStatusUseCase.UseCaseCallback<Void>() {
            @Override public void onSuccess(Void result) { updateLiveData(isLoading,false); updateLiveData(updateSuccess,true);}            @Override public void onError(String message) { updateLiveData(isLoading,false); updateLiveData(errorMessage,message);}        }); }

    public LiveData<Invoice> getInvoice(){ return invoice; }
    public LiveData<List<InvoiceItem>> getItems(){ return items; }
    public LiveData<Boolean> getIsLoading(){ return isLoading; }
    public LiveData<String> getErrorMessage(){ return errorMessage; }
    public LiveData<Boolean> getUpdateSuccess(){ return updateSuccess; }
} 