package com.example.clothingshop.domain.usecase.auth.customer;

import com.example.clothingshop.data.repository.CustomerRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Address;
import com.example.clothingshop.domain.model.Customer;
import com.example.clothingshop.domain.service.AuthService;

import java.util.Date;

public class UpdateCustomerProfileUseCase {
    private final CustomerRepository customerRepository;
    private final AuthService authService;

    public UpdateCustomerProfileUseCase(CustomerRepository customerRepository, AuthService authService) {
        this.customerRepository = customerRepository;
        this.authService = authService;
    }

    /**
     * Cập nhật thông tin cá nhân của khách hàng
     * @param firstName Tên mới
     * @param lastName Họ mới
     * @param gender Giới tính mới
     * @param address Địa chỉ mới
     * @param callback Callback để trả về kết quả
     */
    public void execute(String firstName, String lastName, String gender, Address address,
                        final UseCaseCallback<Customer> callback) {
        // Kiểm tra đăng nhập
        String currentUserId = authService.getCurrentUserId();
        String currentUserType = authService.getCurrentUserType();

        if (currentUserId == null || !"customer".equals(currentUserType)) {
            callback.onError("Người dùng chưa đăng nhập hoặc không phải khách hàng");
            return;
        }

        // Kiểm tra dữ liệu đầu vào
        if (firstName == null || firstName.trim().isEmpty()) {
            callback.onError("Tên không được để trống");
            return;
        }

        if (lastName == null || lastName.trim().isEmpty()) {
            callback.onError("Họ không được để trống");
            return;
        }

        if (address == null || address.getCity() == null || address.getCity().trim().isEmpty()) {
            callback.onError("Địa chỉ không hợp lệ");
            return;
        }

        // Lấy thông tin khách hàng hiện tại
        customerRepository.getCustomerById(currentUserId, new RepositoryCallback<Customer>() {
            @Override
            public void onSuccess(Customer customer) {
                if (customer == null) {
                    callback.onError("Không tìm thấy thông tin khách hàng");
                    return;
                }

                // Cập nhật thông tin khách hàng
                customer.setFirstName(firstName);
                customer.setLastName(lastName);
                customer.setGender(gender);
                customer.setAddress(address);
                customer.setModifiedOn(new Date());

                // Lưu vào cơ sở dữ liệu
                customerRepository.updateCustomer(customer, new RepositoryCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        callback.onSuccess(customer);
                    }

                    @Override
                    public void onError(String message) {
                        callback.onError("Không thể cập nhật thông tin: " + message);
                    }
                });
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể lấy thông tin khách hàng: " + message);
            }
        });
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}