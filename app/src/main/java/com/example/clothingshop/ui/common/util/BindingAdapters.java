package com.example.clothingshop.ui.common.util;

import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.databinding.BindingAdapter;

import com.example.clothingshop.R;
import com.example.clothingshop.domain.model.Money;
import com.example.clothingshop.ui.common.view.RatingView;
import com.google.android.material.card.MaterialCardView;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Lớp chứa các BindingAdapter để sử dụng với Data Binding
 */
public class BindingAdapters {

    /**
     * Đặt visibility của view
     * @param view View cần đặt visibility
     * @param visible true để hiển thị, false để ẩn
     */
    @BindingAdapter("android:visibility")
    public static void setVisibility(View view, boolean visible) {
        view.setVisibility(visible ? View.VISIBLE : View.GONE);
    }

    /**
     * Tải hình ảnh từ URL
     * @param imageView ImageView để hiển thị hình ảnh
     * @param url URL của hình ảnh
     */
    @BindingAdapter("imageUrl")
    public static void loadImage(ImageView imageView, String url) {
        if (url != null && !url.isEmpty()) {
            ImageUtils.loadImage(imageView.getContext(), url, imageView);
        } else {
            imageView.setImageResource(R.drawable.placeholder_image);
        }
    }

    /**
     * Tải hình ảnh từ URL với placeholder và error
     * @param imageView ImageView để hiển thị hình ảnh
     * @param url URL của hình ảnh
     * @param placeholder Drawable placeholder
     * @param error Drawable error
     */
    @BindingAdapter({"imageUrl", "placeholder", "error"})
    public static void loadImage(ImageView imageView, String url, Drawable placeholder, Drawable error) {
        if (url != null && !url.isEmpty()) {
            ImageUtils.loadImage(
                    imageView.getContext(),
                    url,
                    imageView,
                    placeholder != null ? R.drawable.placeholder_image : R.drawable.placeholder_image,
                    error != null ? R.drawable.error_image : R.drawable.error_image
            );
        } else {
            imageView.setImageDrawable(placeholder);
        }
    }

    /**
     * Tải hình ảnh tròn từ URL
     * @param imageView ImageView để hiển thị hình ảnh
     * @param url URL của hình ảnh
     */
    @BindingAdapter("circleImageUrl")
    public static void loadCircleImage(ImageView imageView, String url) {
        if (url != null && !url.isEmpty()) {
            ImageUtils.loadCircleImage(imageView.getContext(), url, imageView);
        } else {
            imageView.setImageResource(R.drawable.placeholder_image);
        }
    }

    /**
     * Tải hình ảnh từ URI
     * @param imageView ImageView để hiển thị hình ảnh
     * @param uri URI của hình ảnh
     */
    @BindingAdapter("imageUri")
    public static void loadImageFromUri(ImageView imageView, Uri uri) {
        if (uri != null) {
            ImageUtils.loadImageFromUri(imageView.getContext(), uri, imageView);
        } else {
            imageView.setImageResource(R.drawable.placeholder_image);
        }
    }

    /**
     * Định dạng giá tiền
     * @param textView TextView để hiển thị giá
     * @param money Đối tượng Money
     */
    @BindingAdapter("money")
    public static void setMoney(TextView textView, Money money) {
        if (money != null) {
            NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
            textView.setText(formatter.format(money.getAmount()));
        } else {
            textView.setText("");
        }
    }

    /**
     * Định dạng giá tiền từ số
     * @param textView TextView để hiển thị giá
     * @param amount Số tiền
     */
    @BindingAdapter("price")
    public static void setPrice(TextView textView, double amount) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        textView.setText(formatter.format(amount));
    }

    /**
     * Định dạng ngày tháng
     * @param textView TextView để hiển thị ngày tháng
     * @param date Đối tượng Date
     */
    @BindingAdapter("date")
    public static void setDate(TextView textView, Date date) {
        if (date != null) {
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            textView.setText(dateFormat.format(date));
        } else {
            textView.setText("");
        }
    }

    /**
     * Định dạng ngày tháng với pattern tùy chỉnh
     * @param textView TextView để hiển thị ngày tháng
     * @param date Đối tượng Date
     * @param pattern Pattern định dạng
     */
    @BindingAdapter({"date", "datePattern"})
    public static void setDate(TextView textView, Date date, String pattern) {
        if (date != null) {
            SimpleDateFormat dateFormat = new SimpleDateFormat(pattern, Locale.getDefault());
            textView.setText(dateFormat.format(date));
        } else {
            textView.setText("");
        }
    }

    /**
     * Đặt đánh giá cho RatingView
     * @param ratingView RatingView
     * @param rating Giá trị đánh giá
     */
    @BindingAdapter("rating")
    public static void setRating(RatingView ratingView, float rating) {
        ratingView.setRating(rating);
    }

    /**
     * Đặt đánh giá và khả năng chỉnh sửa cho RatingView
     * @param ratingView RatingView
     * @param rating Giá trị đánh giá
     * @param editable Khả năng chỉnh sửa
     */
    @BindingAdapter({"rating", "editable"})
    public static void setRating(RatingView ratingView, float rating, boolean editable) {
        ratingView.setRating(rating);
        ratingView.setEditable(editable);
    }
    
    /**
     * Đặt màu cho view từ mã màu hex
     * @param view View cần đặt màu
     * @param colorCode Mã màu dạng hex (ví dụ: #FF0000)
     */
    @BindingAdapter("colorHex")
    public static void setColorFromHex(View view, String colorCode) {
        if (colorCode != null && !colorCode.isEmpty()) {
            try {
                view.setBackgroundColor(Color.parseColor(colorCode));
            } catch (IllegalArgumentException e) {
                // Mã màu không hợp lệ, đặt màu mặc định
                view.setBackgroundColor(Color.WHITE);
            }
        } else {
            view.setBackgroundColor(Color.WHITE);
        }
    }
    
    /**
     * Đặt độ rộng của viền cho MaterialCardView
     * @param cardView MaterialCardView cần đặt viền
     * @param width Độ rộng của viền
     */
    @BindingAdapter("strokeWidth")
    public static void setStrokeWidth(MaterialCardView cardView, float width) {
        cardView.setStrokeWidth((int) width);
    }
}