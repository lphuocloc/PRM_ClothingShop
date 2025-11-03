package com.example.clothingshop.ui.auth.forgotpassword;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.domain.model.Customer;
import com.example.clothingshop.domain.usecase.auth.customer.ForgotPasswordUseCase;

/**
 * ViewModel xử lý logic quên mật khẩu
 */
public class ForgotPasswordViewModel extends ViewModel {

    private final ForgotPasswordUseCase forgotPasswordUseCase;

    // Các trạng thái của quá trình
    public static final int STEP_EMAIL = 1;
    public static final int STEP_OTP = 2;
    public static final int STEP_NEW_PASSWORD = 3;
    public static final int STEP_COMPLETE = 4;

    private final MutableLiveData<Integer> currentStep = new MutableLiveData<>(STEP_EMAIL);
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isSuccess = new MutableLiveData<>(false);
    private final MutableLiveData<String> email = new MutableLiveData<>();

    public ForgotPasswordViewModel(Context context) {
        this.forgotPasswordUseCase = new ForgotPasswordUseCase(context);
    }

    public LiveData<Integer> getCurrentStep() {
        return currentStep;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getIsSuccess() {
        return isSuccess;
    }

    public LiveData<String> getEmail() {
        return email;
    }

    /**
     * Bước 1: Xác minh email và gửi OTP
     */
    public void verifyEmailAndSendOTP(String emailAddress) {
        isLoading.setValue(true);
        email.setValue(emailAddress);
        
        // Kiểm tra email có tồn tại không
        forgotPasswordUseCase.verifyEmail(emailAddress, new ForgotPasswordUseCase.VerificationCallback() {
            @Override
            public void onEmailVerified(Customer customer) {
                // Email tồn tại, gửi OTP
                forgotPasswordUseCase.generateAndSendOTP(
                    new ForgotPasswordUseCase.VerificationCallback() {
                        @Override
                        public void onEmailVerified(Customer customer) {
                            // Không được gọi trong bước này
                        }

                        @Override
                        public void onOTPSent(String otp) {
                            isLoading.postValue(false);
                            currentStep.postValue(STEP_OTP);
                        }
                        
                        @Override
                        public void onOTPVerified() {
                            // Không được gọi trong bước này
                        }

                        @Override
                        public void onPasswordReset(String password) {
                            // Không được gọi trong bước này
                        }

                        @Override
                        public void onError(String message) {
                            isLoading.postValue(false);
                            errorMessage.postValue("Lỗi khi gửi OTP: " + message);
                        }
                    }
                );
            }

            @Override
            public void onOTPSent(String otp) {
                // Không được gọi trong bước này
            }
            
            @Override
            public void onOTPVerified() {
                // Không được gọi trong bước này
            }

            @Override
            public void onPasswordReset(String password) {
                // Không được gọi trong bước này
            }

            @Override
            public void onError(String message) {
                isLoading.postValue(false);
                errorMessage.postValue(message);
            }
        });
    }

    /**
     * Bước 2: Xác minh mã OTP
     */
    public void verifyOTP(String otpCode) {
        isLoading.setValue(true);
        
        forgotPasswordUseCase.verifyOTP(otpCode, new ForgotPasswordUseCase.VerificationCallback() {
            @Override
            public void onEmailVerified(Customer customer) {
                // Không được gọi trong bước này
            }

            @Override
            public void onOTPSent(String otp) {
                // Không được gọi trong bước này
            }
            
            @Override
            public void onOTPVerified() {
                isLoading.postValue(false);
                currentStep.postValue(STEP_NEW_PASSWORD);
            }

            @Override
            public void onPasswordReset(String password) {
                // Không được gọi trong bước này
            }

            @Override
            public void onError(String message) {
                isLoading.postValue(false);
                errorMessage.postValue(message);
            }
        });
    }
    
    /**
     * Bước 3: Đặt lại mật khẩu với mật khẩu mới
     */
    public void resetPasswordWithNewPassword(String newPassword, String confirmPassword) {
        // Kiểm tra xem hai mật khẩu có khớp nhau không
        if (!newPassword.equals(confirmPassword)) {
            errorMessage.setValue("Mật khẩu xác nhận không khớp");
            return;
        }
        
        isLoading.setValue(true);
        
        forgotPasswordUseCase.resetPassword(newPassword, new ForgotPasswordUseCase.VerificationCallback() {
            @Override
            public void onEmailVerified(Customer customer) {
                // Không được gọi trong bước này
            }

            @Override
            public void onOTPSent(String otp) {
                // Không được gọi trong bước này
            }
            
            @Override
            public void onOTPVerified() {
                // Không được gọi trong bước này
            }

            @Override
            public void onPasswordReset(String password) {
                isLoading.postValue(false);
                isSuccess.postValue(true);
                currentStep.postValue(STEP_COMPLETE);
            }

            @Override
            public void onError(String message) {
                isLoading.postValue(false);
                errorMessage.postValue(message);
            }
        });
    }

    /**
     * Yêu cầu gửi lại mã OTP
     */
    public void resendOTP() {
        String emailAddress = email.getValue();
        if (emailAddress != null && !emailAddress.isEmpty()) {
            verifyEmailAndSendOTP(emailAddress);
        } else {
            errorMessage.setValue("Không thể yêu cầu mã OTP mới. Vui lòng thử lại từ đầu.");
            currentStep.setValue(STEP_EMAIL);
        }
    }

    public void clearError() {
        errorMessage.setValue(null);
    }

    /**
     * Factory để tạo ViewModel với context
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
            if (modelClass.isAssignableFrom(ForgotPasswordViewModel.class)) {
                return (T) new ForgotPasswordViewModel(context);
            }
            throw new IllegalArgumentException("Unknown ViewModel class");
        }
    }
} 