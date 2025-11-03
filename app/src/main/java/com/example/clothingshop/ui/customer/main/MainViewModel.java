package com.example.clothingshop.ui.customer.main;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.clothingshop.data.local.SharedPreferencesHelper;
import com.example.clothingshop.data.repository.CategoryRepository;
import com.example.clothingshop.data.repository.CustomerRepository;
import com.example.clothingshop.data.repository.ProductRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Category;
import com.example.clothingshop.domain.model.Customer;
import com.example.clothingshop.domain.model.Product;
import com.example.clothingshop.domain.service.AuthService;
import com.example.clothingshop.domain.usecase.auth.customer.GetCustomerProfileUseCase;
import com.example.clothingshop.domain.usecase.category.GetAllCategoriesUseCase;

import java.util.List;

public class MainViewModel extends AndroidViewModel {

    private final AuthService authService;
    private final GetCustomerProfileUseCase getCustomerProfileUseCase;
    private final GetAllCategoriesUseCase getAllCategoriesUseCase;
    private final ProductRepository productRepository;

    private final MutableLiveData<Customer> currentCustomer = new MutableLiveData<>();
    private final MutableLiveData<List<Category>> categories = new MutableLiveData<>();
    private final MutableLiveData<List<Product>> featuredProducts = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();

    public MainViewModel(@NonNull Application application) {
        super(application);
        
        // Khởi tạo service và repository
        authService = new AuthService(application);
        CustomerRepository customerRepository = new CustomerRepository(application);
        CategoryRepository categoryRepository = new CategoryRepository(application);
        productRepository = new ProductRepository(application);
        
        // Khởi tạo usecase
        getCustomerProfileUseCase = new GetCustomerProfileUseCase(customerRepository, authService);
        getAllCategoriesUseCase = new GetAllCategoriesUseCase(categoryRepository);

        // Tải dữ liệu ban đầu
        loadCurrentCustomer();
        loadCategories();
        loadFeaturedProducts();
    }

    // Getter cho LiveData
    public LiveData<Customer> getCurrentCustomer() {
        return currentCustomer;
    }

    public LiveData<List<Category>> getCategories() {
        return categories;
    }

    public LiveData<List<Product>> getFeaturedProducts() {
        return featuredProducts;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getError() {
        return error;
    }

    // Phương thức tải dữ liệu
    public void loadCurrentCustomer() {
        if (!authService.isLoggedIn()) return;

        isLoading.postValue(true);
        getCustomerProfileUseCase.execute(new GetCustomerProfileUseCase.UseCaseCallback<Customer>() {
            @Override
            public void onSuccess(Customer result) {
                currentCustomer.postValue(result);
                isLoading.postValue(false);
            }

            @Override
            public void onError(String message) {
                error.postValue(message);
                isLoading.postValue(false);
            }
        });
    }

    public void loadCategories() {
        isLoading.postValue(true);
        getAllCategoriesUseCase.execute(new GetAllCategoriesUseCase.UseCaseCallback<List<Category>>() {
            @Override
            public void onSuccess(List<Category> result) {
                categories.postValue(result);
                isLoading.postValue(false);
            }

            @Override
            public void onError(String message) {
                error.postValue(message);
                isLoading.postValue(false);
            }
        });
    }

    public void loadFeaturedProducts() {
        isLoading.postValue(true);
        productRepository.getFeaturedProducts(new RepositoryCallback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> products) {
                featuredProducts.postValue(products);
                isLoading.postValue(false);
            }

            @Override
            public void onError(String message) {
                error.postValue("Không thể tải sản phẩm nổi bật: " + message);
                isLoading.postValue(false);
            }
        });
    }

    public boolean isLoggedIn() {
        return authService.isLoggedIn();
    }

    public String getCurrentUserId() {
        return authService.getCurrentUserId();
    }
} 