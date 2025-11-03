package com.example.clothingshop.ui.admin.profile;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.clothingshop.data.repository.AdminRepository;
import com.example.clothingshop.domain.model.Admin;
import com.example.clothingshop.domain.service.AuthService;
import com.example.clothingshop.domain.usecase.auth.admin.GetAdminProfileUseCase;
import com.example.clothingshop.domain.usecase.auth.shared.LogoutUseCase;
import com.example.clothingshop.ui.common.viewmodel.BaseViewModel;
import com.example.clothingshop.data.local.SharedPreferencesHelper;

public class AdminProfileViewModel extends BaseViewModel {

    private final GetAdminProfileUseCase getAdminProfileUseCase;
    private final LogoutUseCase logoutUseCase;

    private final MutableLiveData<Admin> adminProfile = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> logoutSuccess = new MutableLiveData<>();

    public AdminProfileViewModel(@NonNull Application application) {
        super(application);
        AuthService authService = new AuthService(application);
        AdminRepository adminRepository = new AdminRepository(application);
        getAdminProfileUseCase = new GetAdminProfileUseCase(adminRepository, authService);
        logoutUseCase = new LogoutUseCase(authService);
        loadProfile();
    }

    public void loadProfile() {
        updateLiveData(isLoading, true);
        getAdminProfileUseCase.execute(new GetAdminProfileUseCase.UseCaseCallback<Admin>() {
            @Override public void onSuccess(Admin result) {
                updateLiveData(adminProfile, result);
                updateLiveData(isLoading, false);
            }
            @Override public void onError(String message) {
                updateLiveData(errorMessage, message);
                updateLiveData(isLoading, false);
            }
        });
    }

    public void logout() {
        logoutUseCase.execute(new LogoutUseCase.UseCaseCallback<Void>() {
            @Override public void onSuccess(Void result) {
                new SharedPreferencesHelper(getApplication()).clearUserData();
                updateLiveData(logoutSuccess, true);
            }
            @Override public void onError(String message) { updateLiveData(errorMessage, message); }
        });
    }

    public LiveData<Admin> getAdminProfile() { return adminProfile; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<Boolean> getLogoutSuccess() { return logoutSuccess; }
} 