package com.example.clothingshop.domain.usecase.auth.customer;

import android.content.Context;
import android.util.Patterns;

import com.example.clothingshop.data.repository.CustomerRepository;
import com.example.clothingshop.data.repository.IdentityRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Address;
import com.example.clothingshop.domain.model.Customer;
import com.example.clothingshop.domain.model.Identity;
import com.example.clothingshop.domain.model.UserStatus;
import com.example.clothingshop.domain.model.UserType;
import com.example.clothingshop.domain.service.AuthService;

import java.util.Date;
import java.util.regex.Pattern;

public class RegisterCustomerUseCase {
    private final CustomerRepository customerRepository;
    private final IdentityRepository identityRepository;
    private final AuthService authService;
    
    // Enum cho giới tính
    public enum Gender {
        MALE("Male"),
        FEMALE("Female"),
        OTHER("Other"),
        UNSPECIFIED("Unspecified");
        
        private final String value;
        
        Gender(String value) {
            this.value = value;
        }
        
        public String getValue() {
            return value;
        }
        
        public static Gender fromString(String text) {
            for (Gender gender : Gender.values()) {
                if (gender.value.equalsIgnoreCase(text)) {
                    return gender;
                }
            }
            return UNSPECIFIED;
        }
    }

    /**
     * Constructor với Context
     */
    public RegisterCustomerUseCase(Context context) {
        this.authService = new AuthService(context);
        this.identityRepository = new IdentityRepository(context, authService);
        this.customerRepository = new CustomerRepository(context);
    }

    public RegisterCustomerUseCase(CustomerRepository customerRepository, 
                                  IdentityRepository identityRepository, 
                                  AuthService authService) {
        this.customerRepository = customerRepository;
        this.identityRepository = identityRepository;
        this.authService = authService;
    }

    /**
     * Đăng ký khách hàng mới (phương thức cho ViewModel)
     * @param fullName Họ và tên đầy đủ
     * @param email Email
     * @param phone Số điện thoại
     * @param password Mật khẩu
     * @param address Địa chỉ
     * @param callback Callback
     */
    public void register(String firstName, String lastName, String email, String phone, String password,
                         Address address, final RegisterCallback callback) {

        execute(email, password, firstName, lastName, phone, "Unspecified", address,
                new UseCaseCallback<String>() {
                    @Override
                    public void onSuccess(String result) {
                        callback.onSuccess();
                    }

                    @Override
                    public void onError(String message) {
                        callback.onError(message);
                    }
                });
    }

    /**
     * Đăng ký tài khoản khách hàng mới
     * @param email Email
     * @param password Mật khẩu
     * @param firstName Tên
     * @param lastName Họ
     * @param gender Giới tính
     * @param address Địa chỉ (có thể null)
     * @param callback Callback để trả về kết quả
     */
    public void execute(String email, String password, String firstName, String lastName,String phoneNumber,
                        String gender, Address address, final UseCaseCallback<String> callback) {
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
        
        // Chuyển đổi chuỗi giới tính thành enum
        Gender genderEnum = Gender.fromString(gender);

        // Tạo Identity trước
        Identity identity = new Identity();
        identity.setEmail(email);
        identity.setUserType(UserType.CUSTOMER);
        identity.setPassword(password); // Password sẽ được hash trong repository
        identity.setPhoneNumber(phoneNumber);
        identity.setStatus(UserStatus.ACTIVE.getValue());
        identity.setCreatedOn(new Date());
        identity.setModifiedOn(new Date());
        
        identityRepository.createIdentity(identity, new RepositoryCallback<Identity>() {
            @Override
            public void onSuccess(Identity result) {
                // Identity tạo thành công, giờ tạo Customer
                Customer customer = new Customer();
                customer.setFirstName(firstName);
                customer.setLastName(lastName);
                customer.setGender(genderEnum.getValue());
                customer.setAddress(address); // Có thể null
                customer.setStatus(UserStatus.ACTIVE);
                customer.setCreatedOn(new Date());
                customer.setModifiedOn(new Date());
                customer.setIdentityId(result.getId()); // Liên kết với Identity
                
                customerRepository.insertCustomer(customer, new RepositoryCallback<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        // Đăng nhập sau khi đăng ký thành công
                        authService.saveAuthInfo(customer.getId(), "customer");
                        callback.onSuccess(customer.getId());
                    }

                    @Override
                    public void onError(String message) {
                        callback.onError("Không thể tạo thông tin khách hàng: " + message);
                    }
                });
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    /**
     * Phiên bản đơn giản hơn của phương thức execute, không yêu cầu địa chỉ
     */
    public void execute(String email, String password, String firstName, String lastName, String phoneNumber,
                        String gender, final UseCaseCallback<String> callback) {
        execute(email, password, firstName, lastName, phoneNumber, gender, null, callback);
    }

    private boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    private boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
    
    /**
     * Interface callback cho ViewModel
     */
    public interface RegisterCallback {
        void onSuccess();
        void onError(String message);
    }
}