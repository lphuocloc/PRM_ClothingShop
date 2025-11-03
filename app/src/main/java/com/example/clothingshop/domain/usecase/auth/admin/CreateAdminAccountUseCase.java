package com.example.clothingshop.domain.usecase.auth.admin;

import com.example.clothingshop.data.repository.AdminRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Admin;
import com.example.clothingshop.domain.service.AuthService;

import java.util.Date;
import java.util.regex.Pattern;

public class CreateAdminAccountUseCase {
    private final AdminRepository adminRepository;
    private final AuthService authService;

    public CreateAdminAccountUseCase(AdminRepository adminRepository, AuthService authService) {
        this.adminRepository = adminRepository;
        this.authService = authService;
    }

    /**
     * Tạo tài khoản quản trị viên mới
     * @param email Email (sẽ được sử dụng làm identity)
     * @param password Mật khẩu
     * @param firstName Tên
     * @param lastName Họ
     * @param gender Giới tính
     * @param isSuperAdmin Có phải super admin hay không
     * @param callback Callback để trả về kết quả
     */
    public void execute(String email, String password, String firstName, String lastName,
                        String gender, boolean isSuperAdmin, final UseCaseCallback<String> callback) {
        // Kiểm tra đăng nhập super admin
        String currentUserId = authService.getCurrentUserId();
        String currentUserType = authService.getCurrentUserType();

        if (currentUserId == null || !"admin".equals(currentUserType)) {
            callback.onError("Bạn không có quyền thực hiện thao tác này");
            return;
        }

        // Kiểm tra người dùng hiện tại có phải super admin không
        adminRepository.getAdminById(currentUserId, new RepositoryCallback<Admin>() {
            @Override
            public void onSuccess(Admin currentAdmin) {
                if (currentAdmin == null || !currentAdmin.isSuperAdmin()) {
                    callback.onError("Chỉ Super Admin mới có quyền tạo tài khoản quản trị viên");
                    return;
                }

                // Tiếp tục tạo tài khoản admin mới
                proceedWithAdminCreation(email, password, firstName, lastName, gender, isSuperAdmin, callback);
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể xác minh quyền hạn: " + message);
            }
        });
    }

    private void proceedWithAdminCreation(String email, String password, String firstName,
                                          String lastName, String gender, boolean isSuperAdmin,
                                          final UseCaseCallback<String> callback) {
        // Kiểm tra dữ liệu đầu vào
        if (!isValidEmail(email)) {
            callback.onError("Email không hợp lệ");
            return;
        }

        if (!isValidPassword(password)) {
            callback.onError("Mật khẩu phải có ít nhất 6 ký tự");
            return;
        }

        if (firstName == null || firstName.trim().isEmpty()) {
            callback.onError("Tên không được để trống");
            return;
        }

        if (lastName == null || lastName.trim().isEmpty()) {
            callback.onError("Họ không được để trống");
            return;
        }

        // Kiểm tra xem email đã tồn tại chưa
        adminRepository.getAllAdmins(new RepositoryCallback<java.util.List<Admin>>() {
            @Override
            public void onSuccess(java.util.List<Admin> admins) {
                for (Admin admin : admins) {
                    if (email.equalsIgnoreCase(admin.getIdentityId())) {
                        callback.onError("Email này đã được sử dụng");
                        return;
                    }
                }

                // Tạo tài khoản admin mới
                String adminId = authService.generateNewId();
                String hashedPassword = authService.hashPassword(password);

                // Trong thực tế, cần lưu thông tin xác thực vào một bảng riêng
                // Ở đây chúng ta giả sử email là identityId
                String identityId = email;
                // Tạo đối tượng Admin mới
                Admin newAdmin = new Admin();
                newAdmin.setId(adminId);
                newAdmin.setIdentityId(identityId);
                newAdmin.setFirstName(firstName);
                newAdmin.setLastName(lastName);
                newAdmin.setGender(gender);
                newAdmin.setSuperAdmin(isSuperAdmin);
                newAdmin.setStatus("Active");
                newAdmin.setCreatedOn(new Date());

                // Lưu vào cơ sở dữ liệu
                adminRepository.insertAdmin(newAdmin, new RepositoryCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        callback.onSuccess(adminId);
                    }

                    @Override
                    public void onError(String message) {
                        callback.onError("Không thể tạo tài khoản quản trị viên: " + message);
                    }
                });
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể kiểm tra tài khoản hiện có: " + message);
            }
        });
    }

    private boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        Pattern emailPattern = Pattern.compile("[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+");
        return emailPattern.matcher(email).matches();
    }

    private boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}