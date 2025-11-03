package com.example.clothingshop.ui.auth.forgotpassword;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.R;
import com.example.clothingshop.ui.auth.login.LoginActivity;
import com.example.clothingshop.ui.common.fragment.BaseFragment;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Fragment xử lý quên mật khẩu
 */
public class ForgotPasswordFragment extends BaseFragment {

    private ForgotPasswordViewModel viewModel;
    
    // UI components - Step Email
    private ConstraintLayout layoutStepEmail;
    private EditText editTextEmail;
    private TextInputLayout textInputLayoutEmail;
    private Button buttonVerifyEmail;
    
    // UI components - Step OTP
    private ConstraintLayout layoutStepOTP;
    private EditText editTextOTP;
    private TextInputLayout textInputLayoutOTP;
    private Button buttonVerifyOTP;
    private TextView textViewResendOTP;
    
    // UI components - Step New Password
    private ConstraintLayout layoutStepNewPassword;
    private EditText editTextNewPassword;
    private EditText editTextConfirmPassword;
    private TextInputLayout textInputLayoutNewPassword;
    private TextInputLayout textInputLayoutConfirmPassword;
    private Button buttonResetPassword;
    
    // UI components - Step Complete
    private ConstraintLayout layoutStepComplete;
    private Button buttonBackToLogin;
    
    // Shared components
    private ProgressBar progressBar;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_forgot_password, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        // Khởi tạo ViewModel trước khi gọi super.onViewCreated()
        viewModel = new ViewModelProvider(this, 
                new ForgotPasswordViewModel.Factory(requireContext())).get(ForgotPasswordViewModel.class);
        
        super.onViewCreated(view, savedInstanceState);
    }

    @Override
    protected void initViews(View view) {
        // Ánh xạ các view từ layout hiện tại
        
        // Step Email
        layoutStepEmail = view.findViewById(R.id.layoutStepEmail);
        editTextEmail = view.findViewById(R.id.editTextEmail);
        textInputLayoutEmail = view.findViewById(R.id.textInputLayoutEmail);
        buttonVerifyEmail = view.findViewById(R.id.buttonVerifyEmail);
        
        // Step OTP
        layoutStepOTP = view.findViewById(R.id.layoutStepOTP);
        editTextOTP = view.findViewById(R.id.editTextOTP);
        textInputLayoutOTP = view.findViewById(R.id.textInputLayoutOTP);
        buttonVerifyOTP = view.findViewById(R.id.buttonVerifyOTP);
        textViewResendOTP = view.findViewById(R.id.textViewResendOTP);
        
        // Step New Password
        layoutStepNewPassword = view.findViewById(R.id.layoutStepNewPassword);
        editTextNewPassword = view.findViewById(R.id.editTextNewPassword);
        editTextConfirmPassword = view.findViewById(R.id.editTextConfirmPassword);
        textInputLayoutNewPassword = view.findViewById(R.id.textInputLayoutNewPassword);
        textInputLayoutConfirmPassword = view.findViewById(R.id.textInputLayoutConfirmPassword);
        buttonResetPassword = view.findViewById(R.id.buttonResetPassword);
        
        // Step Complete
        layoutStepComplete = view.findViewById(R.id.layoutStepComplete);
        buttonBackToLogin = view.findViewById(R.id.buttonBackToLogin);
        
        // Shared components
        progressBar = view.findViewById(R.id.progressBar);
    }

    @Override
    protected void setupListeners() {
        // Step Email
        buttonVerifyEmail.setOnClickListener(v -> verifyEmail());
        
        // Step OTP
        buttonVerifyOTP.setOnClickListener(v -> verifyOTP());
        textViewResendOTP.setOnClickListener(v -> resendOTP());
        
        // Step New Password
        buttonResetPassword.setOnClickListener(v -> resetPassword());
        
        // Step Complete
        buttonBackToLogin.setOnClickListener(v -> navigateToLogin());
    }

    @Override
    protected void observeViewModel() {
        // Quan sát trạng thái loading
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            setControlsEnabled(!isLoading);
        });
        
        // Quan sát thông báo lỗi
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), errorMessage -> {
            if (errorMessage != null && !errorMessage.isEmpty()) {
                showToast(errorMessage);
                viewModel.clearError();
            }
        });
        
        // Quan sát bước hiện tại
        viewModel.getCurrentStep().observe(getViewLifecycleOwner(), step -> {
            updateUIForStep(step);
        });
        
        // Quan sát kết quả thành công
        viewModel.getIsSuccess().observe(getViewLifecycleOwner(), isSuccess -> {
            if (isSuccess) {
                showToast(getString(R.string.reset_password_success));
            }
        });
    }
    
    /**
     * Cập nhật giao diện người dùng dựa trên bước hiện tại
     */
    private void updateUIForStep(int step) {
        // Ẩn tất cả các bước
        layoutStepEmail.setVisibility(View.GONE);
        layoutStepOTP.setVisibility(View.GONE);
        layoutStepNewPassword.setVisibility(View.GONE);
        layoutStepComplete.setVisibility(View.GONE);
        
        // Hiển thị bước hiện tại
        switch (step) {
            case ForgotPasswordViewModel.STEP_EMAIL:
                layoutStepEmail.setVisibility(View.VISIBLE);
                break;
            case ForgotPasswordViewModel.STEP_OTP:
                layoutStepOTP.setVisibility(View.VISIBLE);
                break;
            case ForgotPasswordViewModel.STEP_NEW_PASSWORD:
                layoutStepNewPassword.setVisibility(View.VISIBLE);
                break;
            case ForgotPasswordViewModel.STEP_COMPLETE:
                layoutStepComplete.setVisibility(View.VISIBLE);
                break;
        }
    }
    
    /**
     * Bật/tắt các điều khiển dựa trên trạng thái loading
     */
    private void setControlsEnabled(boolean enabled) {
        // Step Email
        buttonVerifyEmail.setEnabled(enabled);
        editTextEmail.setEnabled(enabled);
        
        // Step OTP
        buttonVerifyOTP.setEnabled(enabled);
        editTextOTP.setEnabled(enabled);
        textViewResendOTP.setEnabled(enabled);
        
        // Step New Password
        buttonResetPassword.setEnabled(enabled);
        editTextNewPassword.setEnabled(enabled);
        editTextConfirmPassword.setEnabled(enabled);
        
        // Step Complete
        buttonBackToLogin.setEnabled(enabled);
    }

    /**
     * Xác minh email và gửi OTP
     */
    private void verifyEmail() {
        String email = editTextEmail.getText().toString().trim();
        
        if (validateEmail(email)) {
            viewModel.verifyEmailAndSendOTP(email);
            clearErrors();
        }
    }
    
    /**
     * Xác minh mã OTP
     */
    private void verifyOTP() {
        String otp = editTextOTP.getText().toString().trim();
        
        if (validateOTP(otp)) {
            viewModel.verifyOTP(otp);
            clearErrors();
        }
    }
    
    /**
     * Gửi lại mã OTP
     */
    private void resendOTP() {
        viewModel.resendOTP();
    }
    
    /**
     * Đặt lại mật khẩu
     */
    private void resetPassword() {
        String newPassword = editTextNewPassword.getText().toString().trim();
        String confirmPassword = editTextConfirmPassword.getText().toString().trim();
        
        if (validatePasswords(newPassword, confirmPassword)) {
            viewModel.resetPasswordWithNewPassword(newPassword, confirmPassword);
            clearErrors();
        }
    }
    
    /**
     * Chuyển đến màn hình đăng nhập
     */
    private void navigateToLogin() {
        if (getActivity() != null) {
            getActivity().finish();
        }
    }

    /**
     * Kiểm tra tính hợp lệ của email
     */
    private boolean validateEmail(String email) {
        boolean isValid = true;
        
        if (TextUtils.isEmpty(email)) {
            textInputLayoutEmail.setError(getString(R.string.error_field_required));
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            textInputLayoutEmail.setError(getString(R.string.error_invalid_email));
            isValid = false;
        } else {
            textInputLayoutEmail.setError(null);
        }
        
        return isValid;
    }
    
    /**
     * Kiểm tra tính hợp lệ của mã OTP
     */
    private boolean validateOTP(String otp) {
        boolean isValid = true;
        
        if (TextUtils.isEmpty(otp)) {
            textInputLayoutOTP.setError(getString(R.string.error_field_required));
            isValid = false;
        } else if (otp.length() != 6) {
            textInputLayoutOTP.setError("Mã OTP phải có 6 chữ số");
            isValid = false;
        } else {
            textInputLayoutOTP.setError(null);
        }
        
        return isValid;
    }
    
    /**
     * Kiểm tra tính hợp lệ của mật khẩu
     */
    private boolean validatePasswords(String newPassword, String confirmPassword) {
        boolean isValid = true;
        
        // Kiểm tra mật khẩu mới
        if (TextUtils.isEmpty(newPassword)) {
            textInputLayoutNewPassword.setError(getString(R.string.error_field_required));
            isValid = false;
        } else {
            textInputLayoutNewPassword.setError(null);
        }
        
        // Kiểm tra mật khẩu xác nhận
        if (TextUtils.isEmpty(confirmPassword)) {
            textInputLayoutConfirmPassword.setError(getString(R.string.error_field_required));
            isValid = false;
        } else if (!newPassword.equals(confirmPassword)) {
            textInputLayoutConfirmPassword.setError(getString(R.string.passwords_do_not_match));
            isValid = false;
        } else {
            textInputLayoutConfirmPassword.setError(null);
        }
        
        return isValid;
    }

    /**
     * Xóa các thông báo lỗi
     */
    private void clearErrors() {
        textInputLayoutEmail.setError(null);
        textInputLayoutOTP.setError(null);
        textInputLayoutNewPassword.setError(null);
        textInputLayoutConfirmPassword.setError(null);
    }

    @Override
    public void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
    }

    @Override
    public void hideLoading() {
        progressBar.setVisibility(View.GONE);
    }

    /**
     * Hiển thị thông báo toast
     */
    protected void showToast(String message) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }
} 