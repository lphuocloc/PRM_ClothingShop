package com.example.clothingshop.data.repository;

import android.content.Context;

import com.example.clothingshop.data.database.ClothingDatabase;
import com.example.clothingshop.data.database.DatabaseProvider;
import com.example.clothingshop.domain.model.Identity;
import com.example.clothingshop.domain.service.AuthService;

import java.util.Date;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class IdentityRepository {
    
    private final ClothingDatabase database;
    private final Executor executor;
    private final AuthService authService;

    public IdentityRepository(Context context, AuthService authService) {
        this.database = DatabaseProvider.getInstance(context);
        this.executor = Executors.newSingleThreadExecutor();
        this.authService = authService;
    }
    
    /**
     * Tạo mới một Identity
     * @param identity Identity cần tạo
     * @param callback Callback trả về kết quả
     */
    public void createIdentity(Identity identity, RepositoryCallback<Identity> callback) {
        executor.execute(() -> {
            try {
                // Kiểm tra xem email đã tồn tại chưa
                if (database.identityDao().countByEmail(identity.getEmail()) > 0) {
                    callback.onError("Email đã được sử dụng");
                    return;
                }
                
                // Kiểm tra xem username đã tồn tại chưa (nếu có)
                if (identity.getUsername() != null && !identity.getUsername().isEmpty() && 
                    database.identityDao().countByUsername(identity.getUsername()) > 0) {
                    callback.onError("Tên đăng nhập đã được sử dụng");
                    return;
                }
                
                // Kiểm tra phone number (nếu có)
                if (identity.getPhoneNumber() != null && !identity.getPhoneNumber().isEmpty() &&
                    database.identityDao().countByPhoneNumber(identity.getPhoneNumber()) > 0) {
                    callback.onError("Số điện thoại đã được sử dụng");
                    return;
                }
                
                // Hash password trước khi lưu
                if (identity.getPassword() != null && !identity.getPassword().isEmpty()) {
                    identity.setPassword(authService.hashPassword(identity.getPassword()));
                }
                
                // Set các giá trị mặc định
                if (identity.getStatus() == null) {
                    identity.setStatus("Active");
                }
                
                identity.setCreatedOn(new Date());
                identity.setModifiedOn(new Date());
                identity.setFailedLoginAttempts(0);
                
                // Lưu vào database
                database.identityDao().insert(identity);
                callback.onSuccess(identity);
            } catch (Exception e) {
                callback.onError("Không thể tạo tài khoản: " + e.getMessage());
            }
        });
    }
    
    /**
     * Tìm Identity theo ID
     * @param identityId ID của Identity
     * @param callback Callback trả về kết quả
     */
    public void getIdentityById(String identityId, RepositoryCallback<Identity> callback) {
        executor.execute(() -> {
            try {
                Identity identity = database.identityDao().getIdentityById(identityId);
                if (identity != null) {
                    callback.onSuccess(identity);
                } else {
                    callback.onError("Không tìm thấy tài khoản với ID này");
                }
            } catch (Exception e) {
                callback.onError("Lỗi khi tìm kiếm tài khoản: " + e.getMessage());
            }
        });
    }
    
    /**
     * Tìm Identity theo email
     * @param email Email cần tìm
     * @param callback Callback trả về kết quả
     */
    public void getIdentityByEmail(String email, RepositoryCallback<Identity> callback) {
        executor.execute(() -> {
            try {
                Identity identity = database.identityDao().getIdentityByEmail(email);
                if (identity != null) {
                    callback.onSuccess(identity);
                } else {
                    callback.onError("Không tìm thấy tài khoản với email này");
                }
            } catch (Exception e) {
                callback.onError("Lỗi khi tìm kiếm tài khoản: " + e.getMessage());
            }
        });
    }
    
    /**
     * Cập nhật Identity
     * @param identity Identity cần cập nhật
     * @param callback Callback trả về kết quả
     */
    public void updateIdentity(Identity identity, RepositoryCallback<Identity> callback) {
        executor.execute(() -> {
            try {
                // Đặt thời gian cập nhật
                identity.setModifiedOn(new Date());
                
                // Cập nhật identity
                database.identityDao().update(identity);
                callback.onSuccess(identity);
            } catch (Exception e) {
                callback.onError("Không thể cập nhật tài khoản: " + e.getMessage());
            }
        });
    }
    
    /**
     * Thay đổi mật khẩu
     * @param identityId ID của Identity
     * @param newPassword Mật khẩu mới
     * @param callback Callback trả về kết quả
     */
    public void changePassword(String identityId, String newPassword, RepositoryCallback<Boolean> callback) {
        executor.execute(() -> {
            try {
                // Hash mật khẩu mới
                String hashedPassword = authService.hashPassword(newPassword);
                
                // Cập nhật mật khẩu
                database.identityDao().updatePassword(identityId, hashedPassword);
                callback.onSuccess(true);
            } catch (Exception e) {
                callback.onError("Không thể thay đổi mật khẩu: " + e.getMessage());
            }
        });
    }
    
    /**
     * Kiểm tra đăng nhập
     * @param email Email đăng nhập
     * @param password Mật khẩu
     * @param callback Callback trả về kết quả
     */
    public void verifyLogin(String email, String password, RepositoryCallback<Identity> callback) {
        executor.execute(() -> {
            try {
                Identity identity = database.identityDao().getIdentityByEmail(email);
                
                if (identity == null) {
                    callback.onError("Email hoặc mật khẩu không chính xác");
                    return;
                }
                
                // Kiểm tra trạng thái tài khoản
                if (!"Active".equals(identity.getStatus())) {
                    callback.onError("Tài khoản của bạn đã bị vô hiệu hóa");
                    return;
                }
                
                // Kiểm tra mật khẩu
                String hashedPassword = authService.hashPassword(password);
                if (!hashedPassword.equals(identity.getPassword())) {
                    // Tăng số lần đăng nhập thất bại
                    database.identityDao().incrementFailedLoginAttempts(identity.getId());
                    
                    // Nếu đăng nhập thất bại quá nhiều lần, khóa tài khoản
                    Identity updatedIdentity = database.identityDao().getIdentityById(identity.getId());
                    if (updatedIdentity.getFailedLoginAttempts() >= 5) {
                        database.identityDao().updateStatus(identity.getId(), "Locked");
                        callback.onError("Tài khoản của bạn đã bị khóa do đăng nhập thất bại nhiều lần");
                        return;
                    }
                    
                    callback.onError("Email hoặc mật khẩu không chính xác");
                    return;
                }
                
                // Đăng nhập thành công, cập nhật thời gian đăng nhập và reset số lần thất bại
                database.identityDao().updateLastLogin(identity.getId());
                database.identityDao().resetFailedLoginAttempts(identity.getId());
                
                // Lấy dữ liệu mới nhất
                Identity updatedIdentity = database.identityDao().getIdentityById(identity.getId());
                callback.onSuccess(updatedIdentity);
            } catch (Exception e) {
                callback.onError("Lỗi khi đăng nhập: " + e.getMessage());
            }
        });
    }
    
    /**
     * Lấy tất cả Identity theo loại người dùng
     * @param userType Loại người dùng (customer, employee, admin)
     * @param callback Callback trả về kết quả
     */
    public void getIdentitiesByUserType(String userType, RepositoryCallback<List<Identity>> callback) {
        executor.execute(() -> {
            try {
                List<Identity> identities = database.identityDao().getIdentitiesByUserType(userType);
                callback.onSuccess(identities);
            } catch (Exception e) {
                callback.onError("Lỗi khi lấy danh sách tài khoản: " + e.getMessage());
            }
        });
    }
    
    /**
     * Vô hiệu hóa tài khoản
     * @param identityId ID của Identity
     * @param callback Callback trả về kết quả
     */
    public void disableIdentity(String identityId, RepositoryCallback<Boolean> callback) {
        executor.execute(() -> {
            try {
                database.identityDao().updateStatus(identityId, "Inactive");
                callback.onSuccess(true);
            } catch (Exception e) {
                callback.onError("Không thể vô hiệu hóa tài khoản: " + e.getMessage());
            }
        });
    }
    
    /**
     * Kích hoạt tài khoản
     * @param identityId ID của Identity
     * @param callback Callback trả về kết quả
     */
    public void enableIdentity(String identityId, RepositoryCallback<Boolean> callback) {
        executor.execute(() -> {
            try {
                database.identityDao().updateStatus(identityId, "Active");
                callback.onSuccess(true);
            } catch (Exception e) {
                callback.onError("Không thể kích hoạt tài khoản: " + e.getMessage());
            }
        });
    }
} 