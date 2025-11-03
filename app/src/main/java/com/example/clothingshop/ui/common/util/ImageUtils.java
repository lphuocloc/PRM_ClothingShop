package com.example.clothingshop.ui.common.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Base64;
import android.widget.ImageView;

import androidx.annotation.DrawableRes;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.example.clothingshop.R;

import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;

/**
 * Lớp tiện ích để xử lý hình ảnh
 */
public class ImageUtils {

    /**
     * Tải hình ảnh từ URL và hiển thị trong ImageView
     * @param context Context
     * @param imageUrl URL của hình ảnh
     * @param imageView ImageView để hiển thị hình ảnh
     */
    public static void loadImage(Context context, String imageUrl, ImageView imageView) {
        if (context == null || imageView == null) {
            return;
        }

        Glide.with(context)
                .load(imageUrl)
                .placeholder(R.drawable.placeholder_image)
                .error(R.drawable.error_image)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .into(imageView);
    }

    /**
     * Tải hình ảnh từ URL và hiển thị trong ImageView với tùy chọn
     * @param context Context
     * @param imageUrl URL của hình ảnh
     * @param imageView ImageView để hiển thị hình ảnh
     * @param placeholderResId Resource ID của hình ảnh placeholder
     * @param errorResId Resource ID của hình ảnh lỗi
     */
    public static void loadImage(Context context, String imageUrl, ImageView imageView,
                                @DrawableRes int placeholderResId, @DrawableRes int errorResId) {
        if (context == null || imageView == null) {
            return;
        }

        Glide.with(context)
                .load(imageUrl)
                .placeholder(placeholderResId)
                .error(errorResId)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .into(imageView);
    }

    /**
     * Tải hình ảnh từ URI và hiển thị trong ImageView
     * @param context Context
     * @param imageUri URI của hình ảnh
     * @param imageView ImageView để hiển thị hình ảnh
     */
    public static void loadImageFromUri(Context context, Uri imageUri, ImageView imageView) {
        if (context == null || imageView == null || imageUri == null) {
            return;
        }

        Glide.with(context)
                .load(imageUri)
                .placeholder(R.drawable.placeholder_image)
                .error(R.drawable.error_image)
                .diskCacheStrategy(DiskCacheStrategy.NONE)
                .into(imageView);
    }

    /**
     * Tải hình ảnh tròn từ URL và hiển thị trong ImageView
     * @param context Context
     * @param imageUrl URL của hình ảnh
     * @param imageView ImageView để hiển thị hình ảnh
     */
    public static void loadCircleImage(Context context, String imageUrl, ImageView imageView) {
        if (context == null || imageView == null) {
            return;
        }

        RequestOptions requestOptions = RequestOptions.circleCropTransform()
                .placeholder(R.drawable.placeholder_image)
                .error(R.drawable.error_image);

        Glide.with(context)
                .load(imageUrl)
                .apply(requestOptions)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .into(imageView);
    }

    /**
     * Chuyển đổi Bitmap thành chuỗi Base64
     * @param bitmap Bitmap cần chuyển đổi
     * @return Chuỗi Base64
     */
    public static String bitmapToBase64(Bitmap bitmap) {
        if (bitmap == null) {
            return null;
        }

        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream);
        byte[] byteArray = byteArrayOutputStream.toByteArray();
        return Base64.encodeToString(byteArray, Base64.DEFAULT);
    }

    /**
     * Chuyển đổi chuỗi Base64 thành Bitmap
     * @param base64String Chuỗi Base64
     * @return Bitmap
     */
    public static Bitmap base64ToBitmap(String base64String) {
        if (base64String == null || base64String.isEmpty()) {
            return null;
        }

        byte[] decodedBytes = Base64.decode(base64String, Base64.DEFAULT);
        return BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
    }

    /**
     * Chuyển đổi Uri thành Bitmap
     * @param context Context
     * @param uri Uri của hình ảnh
     * @return Bitmap
     */
    public static Bitmap uriToBitmap(Context context, Uri uri) {
        if (context == null || uri == null) {
            return null;
        }

        try {
            InputStream inputStream = context.getContentResolver().openInputStream(uri);
            return BitmapFactory.decodeStream(inputStream);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Nén Bitmap theo kích thước tối đa
     * @param bitmap Bitmap cần nén
     * @param maxSize Kích thước tối đa (pixel)
     * @return Bitmap đã nén
     */
    public static Bitmap resizeBitmap(Bitmap bitmap, int maxSize) {
        if (bitmap == null) {
            return null;
        }

        int width = bitmap.getWidth();
        int height = bitmap.getHeight();

        float ratio = (float) width / height;

        if (width > height) {
            width = maxSize;
            height = (int) (width / ratio);
        } else {
            height = maxSize;
            width = (int) (height * ratio);
        }

        return Bitmap.createScaledBitmap(bitmap, width, height, true);
    }
} 