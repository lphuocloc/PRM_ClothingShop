package com.example.clothingshop.ui.admin.invoice.list;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.clothingshop.data.repository.InvoiceRepository;
import com.example.clothingshop.domain.model.Invoice;
import com.example.clothingshop.domain.usecase.invoice.admin.DeleteInvoiceUseCase;
import com.example.clothingshop.domain.usecase.invoice.admin.GetAllInvoicesUseCase;
import com.example.clothingshop.ui.common.viewmodel.BaseViewModel;

import java.util.List;

public class AdminInvoiceViewModel extends BaseViewModel {

    private final GetAllInvoicesUseCase getAllInvoicesUseCase;
    private final DeleteInvoiceUseCase deleteInvoiceUseCase;

    private final MutableLiveData<List<Invoice>> invoices = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public AdminInvoiceViewModel(@NonNull Application application){
        super(application);
        InvoiceRepository repo = new InvoiceRepository(application);
        getAllInvoicesUseCase = new GetAllInvoicesUseCase(repo);
        deleteInvoiceUseCase = new DeleteInvoiceUseCase(repo);
        loadInvoices();
    }

    public void loadInvoices(){ updateLiveData(isLoading,true);
        getAllInvoicesUseCase.execute(new GetAllInvoicesUseCase.UseCaseCallback<List<Invoice>>() {
            @Override public void onSuccess(List<Invoice> result) { updateLiveData(invoices,result); updateLiveData(isLoading,false);}            @Override public void onError(String message) { updateLiveData(errorMessage,message); updateLiveData(isLoading,false);}        }); }

    public void deleteInvoice(String id){ updateLiveData(isLoading,true);
        deleteInvoiceUseCase.execute(id, new DeleteInvoiceUseCase.UseCaseCallback<Void>() {
            @Override public void onSuccess(Void result) { loadInvoices(); }
            @Override public void onError(String message) { updateLiveData(errorMessage,message); updateLiveData(isLoading,false);} }); }

    public LiveData<List<Invoice>> getInvoices(){ return invoices; }
    public LiveData<Boolean> getIsLoading(){ return isLoading; }
    public LiveData<String> getErrorMessage(){ return errorMessage; }
} 