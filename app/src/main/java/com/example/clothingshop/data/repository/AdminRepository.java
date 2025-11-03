package com.example.clothingshop.data.repository;

import android.content.Context;

import com.example.clothingshop.data.dao.AdminDao;
import com.example.clothingshop.data.database.ClothingDatabase;
import com.example.clothingshop.data.database.DatabaseProvider;
import com.example.clothingshop.data.local.SharedPreferencesHelper;
import com.example.clothingshop.domain.model.Admin;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class AdminRepository {
    private final AdminDao adminDao;
    private final Executor executor;
    private final SharedPreferencesHelper prefsHelper;
    private final Context context;

    public AdminRepository(Context context) {
        this.context = context;
        ClothingDatabase database = DatabaseProvider.getInstance(context);
        adminDao = database.adminDao();
        executor = Executors.newSingleThreadExecutor();
        prefsHelper = new SharedPreferencesHelper(context);
    }

    public void getAllAdmins(RepositoryCallback<List<Admin>> callback) {
        executor.execute(() -> {
            try {
                List<Admin> admins = adminDao.getAllAdmins();
                callback.onSuccess(admins);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getAdminById(String id, RepositoryCallback<Admin> callback) {
        executor.execute(() -> {
            try {
                Admin admin = adminDao.getAdminById(id);
                callback.onSuccess(admin);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getAdminByIdentityId(String identityId, RepositoryCallback<Admin> callback) {
        executor.execute(() -> {
            try {
                Admin admin = adminDao.getAdminByIdentityId(identityId);
                callback.onSuccess(admin);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }
    
    public void getCurrentAdmin(RepositoryCallback<Admin> callback) {
        executor.execute(() -> {
            try {
                String currentUserId = prefsHelper.getCurrentUserId();
                if (currentUserId != null) {
                    // Thử tìm theo ID trực tiếp trước
                    Admin admin = adminDao.getAdminById(currentUserId);
                    
                    // Nếu không tìm thấy, thử tìm theo identityId
                    if (admin == null) {
                        admin = adminDao.getAdminByIdentityId(currentUserId);
                    }
                    
                    if (admin != null) {
                        callback.onSuccess(admin);
                    } else {
                        callback.onError("Admin not found for ID: " + currentUserId);
                    }
                } else {
                    callback.onError("No logged in user");
                }
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void insertAdmin(Admin admin, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                if (admin.getId() == null) {
                    admin.setId(UUID.randomUUID().toString());
                }
                adminDao.insert(admin);
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void updateAdmin(Admin admin, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                adminDao.update(admin);
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void deleteAdmin(Admin admin, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                adminDao.delete(admin);
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

}