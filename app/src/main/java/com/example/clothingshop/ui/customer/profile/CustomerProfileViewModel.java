package com.example.clothingshop.ui.customer.profile;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.clothingshop.data.repository.CustomerRepository;
import com.example.clothingshop.data.repository.IdentityRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Address;
import com.example.clothingshop.domain.model.Customer;
import com.example.clothingshop.domain.model.Identity;
import com.example.clothingshop.domain.service.AuthService;
import com.example.clothingshop.domain.usecase.auth.customer.GetCustomerProfileUseCase;
import com.example.clothingshop.domain.usecase.auth.customer.UpdateCustomerProfileUseCase;
import com.example.clothingshop.domain.usecase.auth.shared.LogoutUseCase;

public class CustomerProfileViewModel extends AndroidViewModel {

    private static final String TAG = "CustomerProfileViewModel";

    private final AuthService authService;
    private final GetCustomerProfileUseCase getCustomerProfileUseCase;
    private final UpdateCustomerProfileUseCase updateCustomerProfileUseCase;
    private final LogoutUseCase logoutUseCase;
    private final IdentityRepository identityRepository;
    private final CustomerRepository customerRepository;

    private final MutableLiveData<Customer> customerProfile = new MutableLiveData<>();
    private final MutableLiveData<Identity> currentIdentity = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLogoutSuccess = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isUpdateSuccess = new MutableLiveData<>();

    // Avatar tạm lưu dưới dạng Uri; View/Repo khác có thể observe để upload
    private final MutableLiveData<android.net.Uri> avatarUri = new MutableLiveData<>();

    public CustomerProfileViewModel(@NonNull Application application) {
        super(application);
        
        // Khởi tạo service và repository
        authService = new AuthService(application);
        customerRepository = new CustomerRepository(application);
        identityRepository = new IdentityRepository(application, authService);
        
        // Khởi tạo usecase
        getCustomerProfileUseCase = new GetCustomerProfileUseCase(customerRepository, authService);
        updateCustomerProfileUseCase = new UpdateCustomerProfileUseCase(customerRepository, authService);
        logoutUseCase = new LogoutUseCase(authService);
        
        // Tải thông tin khách hàng
        loadCustomerProfile();
    }

    // Getter cho LiveData
    public LiveData<Customer> getCustomerProfile() {
        return customerProfile;
    }

    public LiveData<Identity> getCurrentIdentity() {
        return currentIdentity;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getError() {
        return error;
    }

    public LiveData<Boolean> getIsLogoutSuccess() {
        return isLogoutSuccess;
    }

    public LiveData<Boolean> getIsUpdateSuccess() {
        return isUpdateSuccess;
    }

    public LiveData<android.net.Uri> getAvatarUri() { return avatarUri; }

    /**
     * Gọi khi user chọn ảnh mới – ViewModel (hoặc nơi khác) sẽ chịu trách nhiệm upload và cập nhật.
     */
    public void setAvatarUri(android.net.Uri uri) {
        avatarUri.postValue(uri);
    }

    // Phương thức tải thông tin hồ sơ khách hàng
    public void loadCustomerProfile() {
        if (!authService.isLoggedIn()) {
            Log.e(TAG, "loadCustomerProfile: User not logged in");
            return;
        }

        isLoading.postValue(true);
        getCustomerProfileUseCase.execute(new GetCustomerProfileUseCase.UseCaseCallback<Customer>() {
            @Override
            public void onSuccess(Customer result) {
                Log.d(TAG, "loadCustomerProfile: Success - Customer ID: " + result.getId() + ", IdentityId: " + result.getIdentityId());
                customerProfile.postValue(result);
                isLoading.postValue(false);
                
                // Sau khi lấy được Customer, lấy tiếp Identity
                if (result.getIdentityId() != null && !result.getIdentityId().isEmpty()) {
                    loadIdentityById(result.getIdentityId());
                } else {
                    Log.e(TAG, "loadCustomerProfile: Customer has no identity ID");
                }
            }

            @Override
            public void onError(String message) {
                Log.e(TAG, "loadCustomerProfile: Error - " + message);
                error.postValue(message);
                isLoading.postValue(false);
            }
        });
    }

    // Phương thức tải thông tin Identity theo ID
    private void loadIdentityById(String identityId) {
        Log.d(TAG, "loadIdentityById: Loading identity with ID: " + identityId);
        isLoading.postValue(true);
        identityRepository.getIdentityById(identityId, new RepositoryCallback<Identity>() {
            @Override
            public void onSuccess(Identity result) {
                Log.d(TAG, "loadIdentityById: Success - Email: " + result.getEmail() + ", Phone: " + result.getPhoneNumber());
                currentIdentity.postValue(result);
                isLoading.postValue(false);
            }

            @Override
            public void onError(String message) {
                Log.e(TAG, "loadIdentityById: Error - " + message);
                error.postValue("Không thể tải thông tin đăng nhập: " + message);
                isLoading.postValue(false);
            }
        });
    }

    // Phương thức tải thông tin Identity hiện tại
    public void loadCurrentIdentity() {
        Customer customer = customerProfile.getValue();
        if (customer == null) {
            Log.e(TAG, "loadCurrentIdentity: Customer is null");
            return;
        }
        
        if (customer.getIdentityId() == null || customer.getIdentityId().isEmpty()) {
            Log.e(TAG, "loadCurrentIdentity: IdentityId is null or empty");
            return;
        }
        
        Log.d(TAG, "loadCurrentIdentity: Loading identity with ID: " + customer.getIdentityId());
        loadIdentityById(customer.getIdentityId());
    }

    // Phương thức cập nhật số điện thoại
    public void updatePhoneNumber(String phoneNumber) {
        Identity identity = currentIdentity.getValue();
        if (identity == null) {
            Log.e(TAG, "updatePhoneNumber: Identity is null");
            error.postValue("Không có thông tin tài khoản để cập nhật");
            return;
        }

        // Kiểm tra số điện thoại hợp lệ
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            Log.e(TAG, "updatePhoneNumber: Phone number is empty");
            error.postValue("Số điện thoại không được để trống");
            return;
        }

        // Cập nhật số điện thoại
        Log.d(TAG, "updatePhoneNumber: Updating phone number from " + identity.getPhoneNumber() + " to " + phoneNumber);
        identity.setPhoneNumber(phoneNumber);
        
        isLoading.postValue(true);
        identityRepository.updateIdentity(identity, new RepositoryCallback<Identity>() {
            @Override
            public void onSuccess(Identity result) {
                Log.d(TAG, "updatePhoneNumber: Success - New phone: " + result.getPhoneNumber());
                currentIdentity.postValue(result);
                isLoading.postValue(false);
            }

            @Override
            public void onError(String message) {
                Log.e(TAG, "updatePhoneNumber: Error - " + message);
                error.postValue("Không thể cập nhật số điện thoại: " + message);
                isLoading.postValue(false);
            }
        });
    }

    // Phương thức cập nhật hồ sơ khách hàng
    public void updateProfile(String firstName, String lastName, String gender, Address address) {
        isLoading.postValue(true);
        updateCustomerProfileUseCase.execute(
                firstName, 
                lastName, 
                gender, 
                address, 
                new UpdateCustomerProfileUseCase.UseCaseCallback<Customer>() {
                    @Override
                    public void onSuccess(Customer result) {
                        Log.d(TAG, "updateProfile: Success - Customer updated");
                        customerProfile.postValue(result);
                        isUpdateSuccess.postValue(true);
                        isLoading.postValue(false);
                    }

                    @Override
                    public void onError(String message) {
                        Log.e(TAG, "updateProfile: Error - " + message);
                        error.postValue(message);
                        isUpdateSuccess.postValue(false);
                        isLoading.postValue(false);
                    }
                }
        );
    }

    // Phương thức đăng xuất
    public void logout() {
        isLoading.postValue(true);
        logoutUseCase.execute(new LogoutUseCase.UseCaseCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                // Xoá thông tin SharedPreferences để không tự đăng nhập
                new com.example.clothingshop.data.local.SharedPreferencesHelper(getApplication())
                        .clearUserData();
                isLogoutSuccess.postValue(true);
                isLoading.postValue(false);
            }

            @Override
            public void onError(String message) {
                error.postValue(message);
                isLogoutSuccess.postValue(false);
                isLoading.postValue(false);
            }
        });
    }
} 