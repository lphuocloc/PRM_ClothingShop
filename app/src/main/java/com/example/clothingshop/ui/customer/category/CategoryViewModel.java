package com.example.clothingshop.ui.customer.category;

import android.app.Application;
import android.util.Log;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.clothingshop.data.repository.CategoryRepository;
import com.example.clothingshop.data.repository.ProductRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Category;
import com.example.clothingshop.domain.model.Product;
import com.example.clothingshop.domain.usecase.category.GetAllCategoriesUseCase;
import com.example.clothingshop.domain.usecase.product.GetProductsByCategoryUseCase;

import java.util.List;

public class CategoryViewModel extends AndroidViewModel {

    private static final String TAG = "CategoryViewModel";
    private static final long LOADING_TIMEOUT = 30000; // 30 giây timeout
    
    private final GetAllCategoriesUseCase getAllCategoriesUseCase;
    private final GetProductsByCategoryUseCase getProductsByCategoryUseCase;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private final MutableLiveData<List<Category>> categories = new MutableLiveData<>();
    private final MutableLiveData<List<Product>> products = new MutableLiveData<>();
    private final MutableLiveData<Category> selectedCategory = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    
    // Track current loading operations để tránh duplicate requests
    private String currentLoadingCategoryId = null;
    private Runnable loadingTimeoutRunnable = null;

    public CategoryViewModel(@NonNull Application application) {
        super(application);
        
        try {
            Log.d(TAG, "Khởi tạo CategoryViewModel");
            
            // Khởi tạo repository
            CategoryRepository categoryRepository = new CategoryRepository(application);
            ProductRepository productRepository = new ProductRepository(application);
            
            // Khởi tạo usecase
            getAllCategoriesUseCase = new GetAllCategoriesUseCase(categoryRepository);
            getProductsByCategoryUseCase = new GetProductsByCategoryUseCase(productRepository);
            
            Log.d(TAG, "Khởi tạo CategoryViewModel thành công");
            
            // Tải danh sách danh mục
            loadCategories();
        } catch (Exception e) {
            Log.e(TAG, "Lỗi khởi tạo CategoryViewModel: " + e.getMessage(), e);
            error.postValue("Lỗi khởi tạo ViewModel: " + e.getMessage());
            throw e; // Re-throw để báo lỗi cho ViewModelProvider
        }
    }

    // Getter cho LiveData
    public LiveData<List<Category>> getCategories() {
        return categories;
    }

    public LiveData<List<Product>> getProducts() {
        return products;
    }

    public LiveData<Category> getSelectedCategory() {
        return selectedCategory;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getError() {
        return error;
    }

    // Phương thức tải danh sách danh mục
    public void loadCategories() {
        try {
            Log.d(TAG, "Bắt đầu tải danh sách danh mục");
            setLoadingWithTimeout(true);
            
            getAllCategoriesUseCase.execute(new GetAllCategoriesUseCase.UseCaseCallback<List<Category>>() {
                @Override
                public void onSuccess(List<Category> result) {
                    mainHandler.post(() -> {
                        Log.d(TAG, "Tải danh mục thành công: " + (result != null ? result.size() : 0) + " danh mục");
                        categories.setValue(result);
                        setLoadingWithTimeout(false);
                        
                        // Nếu có danh mục, chọn danh mục đầu tiên
                        if (result != null && !result.isEmpty()) {
                            selectCategory(result.get(0));
                        }
                    });
                }

                @Override
                public void onError(String message) {
                    mainHandler.post(() -> {
                        Log.e(TAG, "Lỗi tải danh mục: " + message);
                        error.setValue(message);
                        setLoadingWithTimeout(false);
                    });
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Lỗi trong loadCategories: " + e.getMessage(), e);
            error.setValue("Lỗi tải danh mục: " + e.getMessage());
            setLoadingWithTimeout(false);
        }
    }

    // Phương thức lấy sản phẩm theo danh mục
    public void loadProductsByCategory(String categoryId) {
        try {
            if (categoryId == null || categoryId.isEmpty()) {
                Log.w(TAG, "CategoryId không hợp lệ: " + categoryId);
                error.setValue("ID danh mục không hợp lệ");
                setLoadingWithTimeout(false);
                return;
            }
            
            // Tránh duplicate requests
            if (categoryId.equals(currentLoadingCategoryId) && Boolean.TRUE.equals(isLoading.getValue())) {
                Log.d(TAG, "Đang tải sản phẩm cho danh mục này, bỏ qua request duplicate: " + categoryId);
                return;
            }
            
            currentLoadingCategoryId = categoryId;
            
            Log.d(TAG, "Bắt đầu tải sản phẩm theo danh mục: " + categoryId);
            setLoadingWithTimeout(true);
            
            getProductsByCategoryUseCase.execute(categoryId, new GetProductsByCategoryUseCase.UseCaseCallback<List<Product>>() {
                @Override
                public void onSuccess(List<Product> result) {
                    mainHandler.post(() -> {
                        // Kiểm tra xem có phải request hiện tại không
                        if (!categoryId.equals(currentLoadingCategoryId)) {
                            Log.d(TAG, "Request cũ, bỏ qua result cho category: " + categoryId);
                            return;
                        }
                        
                        // Đảm bảo result không null - tạo biến final để dùng trong lambda
                        final List<Product> finalResult = (result == null) ? new java.util.ArrayList<>() : result;
                        
                        Log.d(TAG, "Tải sản phẩm thành công cho danh mục " + categoryId + ": " + finalResult.size() + " sản phẩm");
                        products.setValue(finalResult);
                        setLoadingWithTimeout(false);
                        currentLoadingCategoryId = null;
                        
                        // Clear error khi thành công
                        error.setValue("");
                    });
                }

                @Override
                public void onError(String message) {
                    mainHandler.post(() -> {
                        // Kiểm tra xem có phải request hiện tại không
                        if (!categoryId.equals(currentLoadingCategoryId)) {
                            Log.d(TAG, "Request cũ, bỏ qua error cho category: " + categoryId);
                            return;
                        }
                        
                        Log.e(TAG, "Lỗi tải sản phẩm cho danh mục " + categoryId + ": " + message);
                        error.setValue("Lỗi tải sản phẩm: " + message);
                        setLoadingWithTimeout(false);
                        currentLoadingCategoryId = null;
                        
                        // Set empty list khi có lỗi
                        products.setValue(new java.util.ArrayList<>());
                    });
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Exception trong loadProductsByCategory: " + e.getMessage(), e);
            error.setValue("Lỗi tải sản phẩm: " + e.getMessage());
            setLoadingWithTimeout(false);
            currentLoadingCategoryId = null;
            products.setValue(new java.util.ArrayList<>());
        }
    }

    // Phương thức chọn danh mục
    public void selectCategory(Category category) {
        try {
            if (category != null) {
                Log.d(TAG, "Chọn danh mục: " + category.getName() + " (ID: " + category.getId() + ")");
                selectedCategory.setValue(category);
                
                // Reset error trước khi load
                error.setValue("");
                
                loadProductsByCategory(category.getId());
            } else {
                Log.w(TAG, "Category null được truyền vào selectCategory");
                error.setValue("Danh mục không hợp lệ");
                setLoadingWithTimeout(false);
            }
        } catch (Exception e) {
            Log.e(TAG, "Exception trong selectCategory: " + e.getMessage(), e);
            error.setValue("Lỗi chọn danh mục: " + e.getMessage());
            setLoadingWithTimeout(false);
        }
    }

    // Phương thức set loading với timeout để tránh treo vĩnh viễn
    private void setLoadingWithTimeout(boolean loading) {
        // Cancel timeout cũ nếu có
        if (loadingTimeoutRunnable != null) {
            mainHandler.removeCallbacks(loadingTimeoutRunnable);
            loadingTimeoutRunnable = null;
        }
        
        isLoading.setValue(loading);
        
        if (loading) {
            // Tạo timeout để force stop loading nếu quá lâu
            loadingTimeoutRunnable = () -> {
                Log.w(TAG, "Loading timeout, force stop loading");
                isLoading.setValue(false);
                error.setValue("Timeout khi tải dữ liệu");
                currentLoadingCategoryId = null;
            };
            mainHandler.postDelayed(loadingTimeoutRunnable, LOADING_TIMEOUT);
        }
    }

    // Phương thức tìm danh mục theo ID
    public Category findCategoryById(String categoryId) {
        try {
            List<Category> categoryList = categories.getValue();
            if (categoryList != null) {
                for (Category category : categoryList) {
                    if (category.getId().equals(categoryId)) {
                        return category;
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Lỗi trong findCategoryById: " + e.getMessage(), e);
        }
        return null;
    }
    
    @Override
    protected void onCleared() {
        super.onCleared();
        // Cleanup khi ViewModel bị destroy
        if (loadingTimeoutRunnable != null) {
            mainHandler.removeCallbacks(loadingTimeoutRunnable);
        }
        currentLoadingCategoryId = null;
    }
} 