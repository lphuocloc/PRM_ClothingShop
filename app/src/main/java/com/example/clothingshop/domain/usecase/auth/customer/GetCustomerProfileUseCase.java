package com.example.clothingshop.domain.usecase.auth.customer;

import com.example.clothingshop.data.repository.CustomerRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Customer;
import com.example.clothingshop.domain.service.AuthService;

public class GetCustomerProfileUseCase {
    private final CustomerRepository customerRepository;
    private final AuthService authService;

    public GetCustomerProfileUseCase(CustomerRepository customerRepository, AuthService authService) {
        this.customerRepository = customerRepository;
        this.authService = authService;
    }

    /**
     * Lấy thông tin hồ sơ khách hàng hiện tại
     * @param callback Callback để trả về kết quả
     */
    public void execute(final UseCaseCallback<Customer> callback) {
        // Kiểm tra đăng nhập
        String currentUserId = authService.getCurrentUserId();
        String currentUserType = authService.getCurrentUserType();

        if (currentUserId == null || !"customer".equals(currentUserType)) {
            callback.onError("Người dùng chưa đăng nhập hoặc không phải khách hàng");
            return;
        }

        // Lấy thông tin khách hàng
        customerRepository.getCustomerById(currentUserId, new RepositoryCallback<Customer>() {
            @Override
            public void onSuccess(Customer customer) {
                if (customer == null) {
                    callback.onError("Không tìm thấy thông tin khách hàng");
                    return;
                }

                callback.onSuccess(customer);
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể lấy thông tin hồ sơ: " + message);
            }
        });
    }

    /**
     * Lấy thông tin hồ sơ của một khách hàng cụ thể (dùng cho admin)
     * @param customerId ID của khách hàng
     * @param callback Callback để trả về kết quả
     */
    public void executeForSpecificCustomer(String customerId, final UseCaseCallback<Customer> callback) {
        if (customerId == null || customerId.trim().isEmpty()) {
            callback.onError("ID khách hàng không hợp lệ");
            return;
        }

        customerRepository.getCustomerById(customerId, new RepositoryCallback<Customer>() {
            @Override
            public void onSuccess(Customer customer) {
                if (customer == null) {
                    callback.onError("Không tìm thấy thông tin khách hàng");
                    return;
                }

                callback.onSuccess(customer);
            }

            @Override
            public void onError(String message) {
                callback.onError("Không thể lấy thông tin hồ sơ: " + message);
            }
        });
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}