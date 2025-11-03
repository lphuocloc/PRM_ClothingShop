package com.example.clothingshop.domain.usecase.auth.shared;

import com.example.clothingshop.domain.service.AuthService;
import com.example.clothingshop.data.local.SharedPreferencesHelper;

public class LogoutUseCase {
    private final AuthService authService;
    private final SharedPreferencesHelper prefs;

    public LogoutUseCase(AuthService authService) {
        this.authService = authService;
        this.prefs = new SharedPreferencesHelper(authService.getContext());
    }

    /**
     * Đăng xuất tài khoản hiện tại
     * @param callback Callback để trả về kết quả
     */
    public void execute(final UseCaseCallback<Void> callback) {
        // Xóa thông tin đăng nhập
        authService.clearAuthInfo();
        prefs.clearUserData();
        callback.onSuccess(null);
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}