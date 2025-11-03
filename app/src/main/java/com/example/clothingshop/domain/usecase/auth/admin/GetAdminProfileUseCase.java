package com.example.clothingshop.domain.usecase.auth.admin;

import com.example.clothingshop.data.repository.AdminRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Admin;
import com.example.clothingshop.domain.service.AuthService;

public class GetAdminProfileUseCase {
    private final AdminRepository adminRepository;
    private final AuthService authService;

    public GetAdminProfileUseCase(AdminRepository adminRepository, AuthService authService) {
        this.adminRepository = adminRepository;
        this.authService = authService;
    }

    /**
     * Lấy thông tin hồ sơ quản trị viên hiện tại
     * @param callback Callback để trả về kết quả
     */
    public void execute(final UseCaseCallback<Admin> callback) {
        // Kiểm tra đăng nhập
        String currentUserId = authService.getCurrentUserId();
        String currentUserType = authService.getCurrentUserType();

        if (currentUserId == null || !"admin".equals(currentUserType)) {
            callback.onError("Người dùng chưa đăng nhập hoặc không phải quản trị viên");
            return;
        }

        // Lấy thông tin quản trị viên
        adminRepository.getAdminById(currentUserId, new RepositoryCallback<Admin>() {
            @Override
            public void onSuccess(Admin admin) {
                if (admin == null) {
                    callback.onError("Không tìm thấy thông tin quản trị viên");
                    return;
                }

                callback.onSuccess(admin);
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể lấy thông tin hồ sơ: " + message);
            }
        });
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}