package com.example.clothingshop.ui.employee.main;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.clothingshop.data.repository.EmployeeRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Employee;
import com.example.clothingshop.domain.service.AuthService;
import com.example.clothingshop.domain.usecase.auth.shared.LogoutUseCase;
import com.example.clothingshop.domain.usecase.employee.GetEmployeesByPositionUseCase;
import com.example.clothingshop.ui.common.viewmodel.BaseViewModel;

/**
 * ViewModel cho màn hình chính của nhân viên
 */
public class EmployeeMainViewModel extends BaseViewModel {
    
    private final AuthService authService;
    private final GetEmployeesByPositionUseCase getEmployeesByPositionUseCase;
    private final LogoutUseCase logoutUseCase;
    
    private final MutableLiveData<Employee> currentEmployee = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    
    public EmployeeMainViewModel(@NonNull Application application) {
        super(application);
        
        // Khởi tạo các service và usecase
        authService = new AuthService(application);
        EmployeeRepository employeeRepository = new EmployeeRepository(application);
        getEmployeesByPositionUseCase = new GetEmployeesByPositionUseCase(
                employeeRepository, null); // Không cần PositionRepository cho trường hợp này
        logoutUseCase = new LogoutUseCase(authService);
        
        // Tự động tải thông tin nhân viên khi khởi tạo ViewModel
        loadEmployeeProfile();
    }
    
    /**
     * Tải thông tin nhân viên từ usecase
     */
    public void loadEmployeeProfile() {
        String employeeId = authService.getCurrentUserId();
        
        if (employeeId == null || employeeId.isEmpty()) {
            updateLiveData(errorMessage, "Không tìm thấy thông tin đăng nhập");
            return;
        }
        
        updateLiveData(isLoading, true);
        
        // Sử dụng repository trực tiếp vì usecase không hỗ trợ tìm theo identityId
        EmployeeRepository employeeRepository = new EmployeeRepository(getApplication());
        employeeRepository.getEmployeeById(employeeId, new RepositoryCallback<Employee>() {
            @Override
            public void onSuccess(Employee employee) {
                updateLiveData(currentEmployee, employee);
                updateLiveData(isLoading, false);
            }
            
            @Override
            public void onError(String message) {
                updateLiveData(errorMessage, "Không thể tải thông tin nhân viên: " + message);
                updateLiveData(isLoading, false);
            }
        });
    }
    
    /**
     * Đăng xuất khỏi ứng dụng sử dụng LogoutUseCase
     */
    public void logout() {
        logoutUseCase.execute(new LogoutUseCase.UseCaseCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                // Đăng xuất thành công: xoá dữ liệu nhân viên, Activity sẽ điều hướng
                updateLiveData(currentEmployee, null);

                // Xoá thông tin SharedPreferences cũ để SplashActivity không auto-login
                new com.example.clothingshop.data.local.SharedPreferencesHelper(getApplication())
                        .clearUserData();
            }
            
            @Override
            public void onError(String message) {
                updateLiveData(errorMessage, "Không thể đăng xuất: " + message);
            }
        });
    }
    
    // Getters cho LiveData
    public LiveData<Employee> getCurrentEmployee() {
        return currentEmployee;
    }
    
    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }
    
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }
} 