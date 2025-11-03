package com.example.clothingshop.domain.usecase.auth.customer;

import android.content.Context;

import com.example.clothingshop.data.repository.CustomerRepository;
import com.example.clothingshop.data.repository.IdentityRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Customer;
import com.example.clothingshop.domain.model.Identity;
import com.example.clothingshop.domain.service.AuthService;
import com.example.clothingshop.domain.service.EmailService;

import java.util.Date;
import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * UseCase để xử lý quên mật khẩu cho khách hàng
 * Quy trình:
 * 1. Xác minh email tồn tại và thuộc về khách hàng
 * 2. Yêu cầu thông tin cá nhân để xác minh danh tính
 * 3. Gửi mã OTP để xác thực
 * 4. Cho phép người dùng nhập mật khẩu mới
 * 5. Cập nhật mật khẩu trong database
 */
public class ForgotPasswordUseCase {
    private final IdentityRepository identityRepository;
    private final CustomerRepository customerRepository;
    private final AuthService authService;
    private final EmailService emailService;
    
    // Lưu trữ tạm thời cho quá trình xác thực
    private Identity pendingIdentity;
    private Customer pendingCustomer;
    private String generatedOTP;
    private Date otpGeneratedTime;
    private static final long OTP_VALID_DURATION = 5; // OTP có hiệu lực trong 5 phút

    public ForgotPasswordUseCase(Context context) {
        this.authService = new AuthService(context);
        this.identityRepository = new IdentityRepository(context, authService);
        this.customerRepository = new CustomerRepository(context);
        this.emailService = new EmailService(context);
    }

    /**
     * Bước 1: Xác minh email và tìm thông tin khách hàng
     * @param email Email cần đặt lại mật khẩu
     * @param callback Callback trả về kết quả
     */
    public void verifyEmail(String email, final VerificationCallback callback) {
        if (email == null || email.trim().isEmpty()) {
            callback.onError("Email không được để trống");
            return;
        }

        // Kiểm tra email có tồn tại không
        identityRepository.getIdentityByEmail(email, new RepositoryCallback<Identity>() {
            @Override
            public void onSuccess(Identity identity) {
                // Kiểm tra xem identity có phải là của khách hàng không
                if (identity.getUserType() != null && identity.getUserType().toString().equals("CUSTOMER")) {
                    pendingIdentity = identity;
                    
                    // Lấy thông tin khách hàng để xác minh
                    customerRepository.getCustomerByIdentityId(identity.getId(), new RepositoryCallback<Customer>() {
                        @Override
                        public void onSuccess(Customer customer) {
                            pendingCustomer = customer;
                            callback.onEmailVerified(customer);
                        }

                        @Override
                        public void onError(String message) {
                            callback.onError("Không tìm thấy thông tin khách hàng: " + message);
                        }
                    });
                } else {
                    callback.onError("Email này không thuộc về tài khoản khách hàng");
                }
            }

            @Override
            public void onError(String message) {
                callback.onError("Không tìm thấy tài khoản với email này");
            }
        });
    }

    /**
     * Bước 2: Tạo và gửi mã OTP
     * @param callback Callback trả về kết quả
     */
    public void generateAndSendOTP(final VerificationCallback callback) {
        // Tạo mã OTP ngẫu nhiên 6 chữ số
        Random random = new Random();
        int otp = 100000 + random.nextInt(900000);
        generatedOTP = String.valueOf(otp);
        otpGeneratedTime = new Date();
        
        // Gửi OTP qua email
        String fullName = pendingCustomer.getFirstName() + " " + pendingCustomer.getLastName();
        emailService.sendOtpEmail(pendingIdentity.getEmail(), fullName, generatedOTP, new EmailService.EmailCallback() {
            @Override
            public void onSuccess() {
                callback.onOTPSent(generatedOTP);
            }

            @Override
            public void onError(String message) {
                // Trong trường hợp không gửi được email, vẫn trả về OTP để demo
                callback.onError("Không thể gửi email: " + message + ". Mã OTP của bạn là: " + generatedOTP);
            }
        });
    }
    
    /**
     * Bước 3: Xác minh mã OTP
     * @param otpCode Mã OTP người dùng nhập
     * @param callback Callback trả về kết quả
     */
    public void verifyOTP(String otpCode, final VerificationCallback callback) {
        if (generatedOTP == null || otpGeneratedTime == null) {
            callback.onError("Chưa có mã OTP nào được tạo");
            return;
        }
        
        // Kiểm tra thời gian hiệu lực của OTP
        Date now = new Date();
        long diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(now.getTime() - otpGeneratedTime.getTime());
        
        if (diffInMinutes > OTP_VALID_DURATION) {
            callback.onError("Mã OTP đã hết hạn. Vui lòng yêu cầu mã mới");
            return;
        }
        
        // Kiểm tra mã OTP
        if (generatedOTP.equals(otpCode)) {
            // OTP hợp lệ, thông báo xác thực thành công để người dùng nhập mật khẩu mới
            callback.onOTPVerified();
        } else {
            callback.onError("Mã OTP không chính xác");
        }
    }
    
    /**
     * Bước 4: Đặt lại mật khẩu với mật khẩu do người dùng nhập
     * @param newPassword Mật khẩu mới do người dùng nhập
     * @param callback Callback trả về kết quả
     */
    public void resetPassword(String newPassword, final VerificationCallback callback) {
        if (pendingIdentity == null) {
            callback.onError("Phiên xác thực đã hết hạn, vui lòng thực hiện lại từ đầu");
            return;
        }
        
        // Kiểm tra độ mạnh của mật khẩu
        if (!isPasswordStrong(newPassword)) {
            callback.onError("Mật khẩu phải có ít nhất 8 ký tự, bao gồm chữ hoa, chữ thường, số và ký tự đặc biệt");
            return;
        }
        
        identityRepository.changePassword(pendingIdentity.getId(), newPassword, new RepositoryCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean result) {
                callback.onPasswordReset(newPassword);
                // Xóa dữ liệu tạm sau khi hoàn tất
                clearPendingData();
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể đặt lại mật khẩu: " + message);
            }
        });
    }
    
    /**
     * Kiểm tra độ mạnh của mật khẩu
     * @param password Mật khẩu cần kiểm tra
     * @return true nếu mật khẩu đủ mạnh, false nếu không
     */
    private boolean isPasswordStrong(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        
        boolean hasUpperCase = false;
        boolean hasLowerCase = false;
        boolean hasDigit = false;
        boolean hasSpecialChar = false;
        
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                hasUpperCase = true;
            } else if (Character.isLowerCase(c)) {
                hasLowerCase = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            } else if (!Character.isLetterOrDigit(c)) {
                hasSpecialChar = true;
            }
        }
        
        return hasUpperCase && hasLowerCase && hasDigit && hasSpecialChar;
    }
    
    /**
     * Xóa dữ liệu tạm sau khi hoàn tất quá trình
     */
    private void clearPendingData() {
        pendingIdentity = null;
        pendingCustomer = null;
        generatedOTP = null;
        otpGeneratedTime = null;
    }

    /**
     * Callback cho quá trình xác thực
     */
    public interface VerificationCallback {
        void onEmailVerified(Customer customer);
        void onOTPSent(String otp);
        void onOTPVerified(); // Thêm callback mới cho xác thực OTP thành công
        void onPasswordReset(String newPassword);
        void onError(String message);
    }
    
    /**
     * Gửi email đặt lại mật khẩu
     * @param email Email cần đặt lại mật khẩu
     * @param callback Callback trả về kết quả
     */
    public void sendResetPasswordEmail(String email, final ForgotPasswordCallback callback) {
        if (email == null || email.trim().isEmpty()) {
            callback.onError("Email không được để trống");
            return;
        }

        // Kiểm tra email có tồn tại không
        identityRepository.getIdentityByEmail(email, new RepositoryCallback<Identity>() {
            @Override
            public void onSuccess(Identity identity) {
                // Gửi email đặt lại mật khẩu
                emailService.sendResetPasswordEmail(email, new EmailService.EmailCallback() {
                    @Override
                    public void onSuccess() {
                        callback.onSuccess();
                    }

                    @Override
                    public void onError(String message) {
                        callback.onError("Không thể gửi email: " + message);
                    }
                });
            }

            @Override
            public void onError(String message) {
                callback.onError("Không tìm thấy tài khoản với email này");
            }
        });
    }
    
    /**
     * Interface callback cho quá trình gửi email đặt lại mật khẩu
     */
    public interface ForgotPasswordCallback {
        void onSuccess();
        void onError(String message);
    }
} 