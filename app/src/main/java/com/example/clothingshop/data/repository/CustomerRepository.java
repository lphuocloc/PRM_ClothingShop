package com.example.clothingshop.data.repository;

import android.content.Context;

import com.example.clothingshop.data.dao.CustomerDao;
import com.example.clothingshop.data.database.ClothingDatabase;
import com.example.clothingshop.data.database.DatabaseProvider;
import com.example.clothingshop.domain.model.Customer;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class CustomerRepository {
    private final CustomerDao customerDao;
    private final Executor executor;

    public CustomerRepository(Context context) {
        ClothingDatabase database = DatabaseProvider.getInstance(context);
        customerDao = database.customerDao();
        executor = Executors.newSingleThreadExecutor();
    }

    public void getAllCustomers(RepositoryCallback<List<Customer>> callback) {
        executor.execute(() -> {
            try {
                List<Customer> customers = customerDao.getAllCustomers();
                callback.onSuccess(customers);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getCustomerById(String id, RepositoryCallback<Customer> callback) {
        executor.execute(() -> {
            try {
                Customer customer = customerDao.getCustomerById(id);
                callback.onSuccess(customer);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getCustomerByIdentityId(String identityId, RepositoryCallback<Customer> callback) {
        executor.execute(() -> {
            try {
                Customer customer = customerDao.getCustomerByIdentityId(identityId);
                callback.onSuccess(customer);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void insertCustomer(Customer customer, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                if (customer.getId() == null) {
                    customer.setId(UUID.randomUUID().toString());
                }
                customerDao.insert(customer);
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void updateCustomer(Customer customer, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                customerDao.update(customer);
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void deleteCustomer(Customer customer, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                customerDao.delete(customer);
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }
}