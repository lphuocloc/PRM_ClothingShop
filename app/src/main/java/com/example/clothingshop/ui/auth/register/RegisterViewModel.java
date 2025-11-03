package com.example.clothingshop.ui.auth.register;

import android.annotation.SuppressLint;
import android.app.Application;
import android.content.Context;
import android.util.Patterns;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.R;
import com.example.clothingshop.data.repository.CustomerRepository;
import com.example.clothingshop.data.repository.IdentityRepository;
import com.example.clothingshop.domain.model.Address;
import com.example.clothingshop.domain.model.Customer;
import com.example.clothingshop.domain.model.Identity;
import com.example.clothingshop.domain.model.UserStatus;
import com.example.clothingshop.domain.model.UserType;
import com.example.clothingshop.domain.service.AuthService;
import com.example.clothingshop.domain.usecase.auth.customer.RegisterCustomerUseCase;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * ViewModel xử lý logic đăng ký người dùng
 */
public class RegisterViewModel extends ViewModel {

    private final RegisterCustomerUseCase registerCustomerUseCase;

    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isRegistrationSuccessful = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> registrationSuccess = new MutableLiveData<>(false);
    private final MutableLiveData<String> toastErrorMessage = new MutableLiveData<>();

    public RegisterViewModel(Context context) {
        this.registerCustomerUseCase = new RegisterCustomerUseCase(context);
    }

    /**
     * Đăng ký người dùng mới
     * @param firstName Tên
     * @param lastName Họ
     * @param email Email
     * @param phone Số điện thoại
     * @param password Mật khẩu
     * @param address Địa chỉ
     */
    public void register(String firstName, String lastName, String email, String phone, 
                         String password, Address address) {
        isLoading.setValue(true);
        

        registerCustomerUseCase.register(firstName,lastName, email, phone, password, address,
                new RegisterCustomerUseCase.RegisterCallback() {
            @Override
            public void onSuccess() {
                isLoading.postValue(false);
                isRegistrationSuccessful.postValue(true);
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
     * Lấy kết quả đăng ký
     * @return LiveData<Boolean> kết quả đăng ký
     */
    public LiveData<Boolean> getIsRegistrationSuccessful() {
        return isRegistrationSuccessful;
    }

    /**
     * Factory cho RegisterViewModel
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
            if (modelClass.isAssignableFrom(RegisterViewModel.class)) {
                return (T) new RegisterViewModel(context);
            }
            throw new IllegalArgumentException("Unknown ViewModel class");
        }
    }

    public void registerCustomer(String fullName, String email, String phone, String gender, String password) {
        isLoading.setValue(true);
        
        // Xử lý tên đầy đủ
        String firstName = fullName;
        String lastName = "";
        if (fullName.contains(" ")) {
            int lastSpaceIndex = fullName.lastIndexOf(" ");
            firstName = fullName.substring(0, lastSpaceIndex).trim();
            lastName = fullName.substring(lastSpaceIndex).trim();
        }
        
        // Sử dụng RegisterCustomerUseCase để đăng ký khách hàng
        registerCustomerUseCase.execute(email, password, firstName, lastName, phone,
                gender, new RegisterCustomerUseCase.UseCaseCallback<String>() {
            @Override
            public void onSuccess(String customerId) {
                isLoading.postValue(false);
                registrationSuccess.postValue(true);
            }

            @Override
            public void onError(String message) {
                isLoading.postValue(false);
                toastErrorMessage.postValue(message);
            }
        });
    }

    /**
     * Đăng ký khách hàng với địa chỉ
     */
    public void registerCustomer(String fullName, String email, String phone, String gender,
                                String houseNumber, String street, String ward, String district, String city, 
                                String password) {
        isLoading.setValue(true);
        
        // Xử lý tên đầy đủ
        String firstName = fullName;
        String lastName = "";
        if (fullName.contains(" ")) {
            int lastSpaceIndex = fullName.lastIndexOf(" ");
            firstName = fullName.substring(0, lastSpaceIndex).trim();
            lastName = fullName.substring(lastSpaceIndex).trim();
        }
        
        // Tạo đối tượng Address
        Address address = null;
        if (houseNumber != null && !houseNumber.isEmpty() && city != null && !city.isEmpty()) {
            address = new Address(houseNumber, street, ward, district, city);
        }
        
        // Sử dụng RegisterCustomerUseCase để đăng ký khách hàng
        registerCustomerUseCase.execute(email, password, firstName, lastName, phone,
                gender, address, new RegisterCustomerUseCase.UseCaseCallback<String>() {
            @Override
            public void onSuccess(String customerId) {
                isLoading.postValue(false);
                registrationSuccess.postValue(true);
            }

            @Override
            public void onError(String message) {
                isLoading.postValue(false);
                toastErrorMessage.postValue(message);
            }
        });
    }

    public boolean validateInputs(String fullName, String email, String phone, String password, String confirmPassword) {
        String message;

        // Kiểm tra email
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            message = "Email không hợp lệ";
            errorMessage.setValue(message);
            return false;
        }
        
        // Kiểm tra tên đầy đủ
        if (fullName.isEmpty()) {
            message = "Họ tên không được để trống";
            errorMessage.setValue(message);
            return false;
        }
        
        // Kiểm tra số điện thoại
        if (phone.isEmpty() || phone.length() < 10) {
            message = "Số điện thoại không hợp lệ";
            errorMessage.setValue(message);
            return false;
        }
        
        // Kiểm tra mật khẩu
        if (password.isEmpty() || password.length() < 6) {
            message = "Mật khẩu phải có ít nhất 6 ký tự";
            errorMessage.setValue(message);
            return false;
        }
        
        // Kiểm tra xác nhận mật khẩu
        if (!password.equals(confirmPassword)) {
            message = "Mật khẩu xác nhận không khớp";
            errorMessage.setValue(message);
            return false;
        }
        
        return true;
    }

    public void clearErrors() {
        errorMessage.setValue(null);
        toastErrorMessage.setValue(null);
    }
    
    /**
     * Lấy thông báo lỗi toast
     */
    public LiveData<String> getToastErrorMessage() {
        return toastErrorMessage;
    }
    
    /**
     * Lấy kết quả đăng ký
     */
    public LiveData<Boolean> getRegistrationSuccess() {
        return registrationSuccess;
    }
} 