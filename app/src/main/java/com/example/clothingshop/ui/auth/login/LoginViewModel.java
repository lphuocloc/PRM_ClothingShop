package com.example.clothingshop.ui.auth.login;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.data.local.SharedPreferencesHelper;
import com.example.clothingshop.domain.model.LoginResult;
import com.example.clothingshop.domain.usecase.auth.shared.LoginUseCase;

/**
 * ViewModel xử lý logic đăng nhập
 */
public class LoginViewModel extends ViewModel {

    private final LoginUseCase loginUseCase;
    private final SharedPreferencesHelper preferencesHelper;
    private final Context appContext;

    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<LoginResult> loginResult = new MutableLiveData<>();

    public LoginViewModel(Context context) {
        this.appContext = context.getApplicationContext();
        this.loginUseCase = new LoginUseCase(appContext);
        this.preferencesHelper = new SharedPreferencesHelper(appContext);
    }

    /**
     * Đăng nhập với email và mật khẩu
     * @param email Email người dùng
     * @param password Mật khẩu người dùng
     */
    public void login(String email, String password) {
        isLoading.setValue(true);
        
        loginUseCase.login(email, password, new LoginUseCase.LoginCallback() {
            @Override
            public void onSuccess(LoginResult result) {
                isLoading.postValue(false);
                
                // Lưu thông tin đăng nhập vào SharedPreferences
                if (result.isSuccessful()) {
                    // Lưu vào SharedPreferencesHelper (cũ)
                    preferencesHelper.saveUserInfo(
                            result.getUserId(),
                            result.getUserType()
                    );

                    // Lưu đồng bộ vào AuthService để các màn hình khác sử dụng
                    new com.example.clothingshop.domain.service.AuthService(appContext)
                            .saveAuthInfo(result.getUserId(), result.getUserType().getValue());
                }
                
                loginResult.postValue(result);
            }

            @Override
            public void onError(String message) {
                isLoading.postValue(false);
                errorMessage.postValue(message);
            }
        });
    }

    /**
     * Xóa thông báo lỗi
     */
    public void clearError() {
        errorMessage.setValue(null);
    }

    /**
     * Lấy trạng thái loading
     * @return LiveData<Boolean> trạng thái loading
     */
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    /**
     * Lấy thông báo lỗi
     * @return LiveData<String> thông báo lỗi
     */
    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    /**
     * Lấy kết quả đăng nhập
     * @return LiveData<LoginResult> kết quả đăng nhập
     */
    public LiveData<LoginResult> getLoginResult() {
        return loginResult;
    }

    /**
     * Factory cho LoginViewModel
     */
    public static class Factory implements ViewModelProvider.Factory {
        private final Context context;

        public Factory(Context context) {
            this.context = context;
        }

        @NonNull
        @Override
        @SuppressWarnings("unchecked")
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (modelClass.isAssignableFrom(LoginViewModel.class)) {
                return (T) new LoginViewModel(context);
            }
            throw new IllegalArgumentException("Unknown ViewModel class");
        }
    }
} 