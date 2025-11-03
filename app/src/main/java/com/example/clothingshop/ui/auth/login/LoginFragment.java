package com.example.clothingshop.ui.auth.login;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.R;
import com.example.clothingshop.domain.model.LoginResult;
import com.example.clothingshop.ui.auth.forgotpassword.ForgotPasswordActivity;
import com.example.clothingshop.ui.auth.login.LoginActivity;
import com.example.clothingshop.ui.auth.register.RegisterActivity;
import com.example.clothingshop.ui.common.fragment.BaseFragment;
import com.example.clothingshop.ui.customer.main.MainActivity;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Fragment xử lý đăng nhập người dùng
 */
public class LoginFragment extends BaseFragment {

    private LoginViewModel viewModel;
    
    // UI components
    private EditText editTextEmail;
    private EditText editTextPassword;
    private TextInputLayout textInputLayoutEmail;
    private TextInputLayout textInputLayoutPassword;
    private Button buttonLogin;
    private TextView textViewForgotPassword;
    private TextView textViewRegister;
    private ProgressBar progressBar;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_login, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        // Khởi tạo ViewModel trước khi gọi super.onViewCreated()
        viewModel = new ViewModelProvider(this, 
                new LoginViewModel.Factory(requireContext())).get(LoginViewModel.class);
        
        super.onViewCreated(view, savedInstanceState);
    }

    @Override
    protected void initViews(View view) {
        editTextEmail = view.findViewById(R.id.editTextEmail);
        editTextPassword = view.findViewById(R.id.editTextPassword);
        textInputLayoutEmail = view.findViewById(R.id.textInputLayoutEmail);
        textInputLayoutPassword = view.findViewById(R.id.textInputLayoutPassword);
        buttonLogin = view.findViewById(R.id.buttonLogin);
        textViewForgotPassword = view.findViewById(R.id.textViewForgotPassword);
        textViewRegister = view.findViewById(R.id.textViewRegister);
        progressBar = view.findViewById(R.id.progressBar);
    }

    @Override
    protected void setupListeners() {
        buttonLogin.setOnClickListener(v -> attemptLogin());
        
        textViewForgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), ForgotPasswordActivity.class);
            startActivity(intent);
        });
        
        textViewRegister.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), RegisterActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void observeViewModel() {
        // Quan sát trạng thái loading
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            buttonLogin.setEnabled(!isLoading);
        });
        
        // Quan sát thông báo lỗi
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), errorMessage -> {
            if (errorMessage != null && !errorMessage.isEmpty()) {
                showToast(errorMessage);
                viewModel.clearError();
            }
        });
        
        // Quan sát kết quả đăng nhập
        viewModel.getLoginResult().observe(getViewLifecycleOwner(), loginResult -> {
            if (loginResult != null) {
                handleLoginResult(loginResult);
            }
        });
    }
    
    private void attemptLogin() {
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();
        
        clearErrors();
        
        if (validateInput(email, password)) {
            viewModel.login(email, password);
        }
    }
    
    private boolean validateInput(String email, String password) {
        boolean isValid = true;
        
        if (email.isEmpty()) {
            textInputLayoutEmail.setError(getString(R.string.email_required));
            isValid = false;
        }
        
        if (password.isEmpty()) {
            textInputLayoutPassword.setError(getString(R.string.password_required));
            isValid = false;
        }
        
        return isValid;
    }
    
    private void clearErrors() {
        textInputLayoutEmail.setError(null);
        textInputLayoutPassword.setError(null);
    }
    
    private void handleLoginResult(LoginResult loginResult) {
        if (loginResult.isSuccessful()) {
            showToast("Đăng nhập thành công");
            
            // Chuyển hướng dựa trên loại người dùng
            if (loginResult.getUserType() != null) {
                switch (loginResult.getUserType()) {
                    case CUSTOMER:
                         navigateToCustomerMain();
                        showToast("Chức năng khách hàng đang phát triển");
                        break;
                    case EMPLOYEE:
                        navigateToEmployeeMain();
                        break;
                    case ADMIN:
                        navigateToAdminMain();
                        break;
                }
            }
        } else {
            showToast("Đăng nhập thất bại. Vui lòng kiểm tra lại thông tin.");
        }
    }

    private void navigateToCustomerMain() {
        Intent intent = new Intent(requireContext(), MainActivity.class);
        startActivity(intent);
        requireActivity().finish();
    }

    private void navigateToEmployeeMain() {
        Intent intent = new Intent(requireContext(), com.example.clothingshop.ui.employee.main.EmployeeMainActivity.class);
        startActivity(intent);
        requireActivity().finish();
    }

    private void navigateToAdminMain(){
        Intent intent = new Intent(requireContext(), com.example.clothingshop.ui.admin.main.AdminMainActivity.class);
        startActivity(intent);
        requireActivity().finish();
    }

    @Override
    public void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
    }
    
    @Override
    public void hideLoading() {
        progressBar.setVisibility(View.GONE);
    }
} 