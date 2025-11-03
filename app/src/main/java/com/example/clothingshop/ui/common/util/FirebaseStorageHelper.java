package com.example.clothingshop.ui.common.util;

import android.net.Uri;
import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.util.UUID;

/**
 * Tiện ích upload ảnh lên Firebase Storage và trả về downloadUrl
 */
public class FirebaseStorageHelper {
    private static final String TAG = "FirebaseStorageHelper";

    public interface UploadCallback {
        void onSuccess(String downloadUrl);
        void onError(String message);
    }

    /**
     * Tải file lên Firebase Storage
     * @param imageUri Uri file local
     * @param folder thư mục trên storage, ví dụ "product_images"
     */
    public static void uploadImage(Uri imageUri, String folder, UploadCallback callback){
        if(imageUri==null){ 
            callback.onError("Uri rỗng"); 
            return; 
        }
        
        // Đảm bảo đã đăng nhập trước khi upload
        if(FirebaseAuth.getInstance().getCurrentUser()==null){
            FirebaseAuth.getInstance().signInAnonymously()
                .addOnSuccessListener(authResult -> {
                    Log.d(TAG, "Anonymous auth inside upload success");
                    startUpload(imageUri,folder,callback);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Anonymous auth inside upload failed: "+e.getMessage());
                    callback.onError("Không thể xác thực Firebase: "+e.getMessage());
                });
        } else {
            startUpload(imageUri,folder,callback);
        }
    }

    private static void startUpload(Uri imageUri,String folder,UploadCallback callback){
        try {
            String fileName = UUID.randomUUID().toString()+".jpg";
            StorageReference ref = FirebaseStorage.getInstance().getReference().child(folder+"/"+fileName);
            UploadTask task = ref.putFile(imageUri);
            task.addOnFailureListener(e -> {
                Log.e(TAG, "Upload failed: " + e.getMessage());
                if(callback!=null) callback.onError("Lỗi tải lên: " + e.getMessage());
            }).addOnSuccessListener(snap -> {
                ref.getDownloadUrl().addOnSuccessListener(uri -> {
                    if(callback!=null) callback.onSuccess(uri.toString());
                }).addOnFailureListener(e -> {
                    Log.e(TAG, "Get download URL failed: " + e.getMessage());
                    if(callback!=null) callback.onError("Lỗi lấy URL: " + e.getMessage());
                });
            });
        } catch (Exception e) {
            Log.e(TAG, "Exception during upload: " + e.getMessage());
            if(callback!=null) callback.onError("Lỗi: " + e.getMessage());
        }
    }
    
    /**
     * Tạo đường dẫn tạm thời cho hình ảnh
     * @return Đường dẫn tạm thời
     */
    public static String getPlaceholderImageUrl() {
        return "https://via.placeholder.com/150";
    }
} 