package com.example.clothingshop.ui.common.view;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.example.clothingshop.R;

/**
 * View tùy chỉnh để hiển thị đánh giá sao
 */
public class RatingView extends LinearLayout {

    private static final int MAX_STARS = 5;
    
    private float rating = 0;
    private boolean isEditable = false;
    private boolean showRatingText = true;
    
    private LinearLayout starsContainer;
    private TextView textViewRating;
    private ImageView[] stars;
    
    private OnRatingChangedListener ratingChangedListener;

    public interface OnRatingChangedListener {
        void onRatingChanged(float rating);
    }

    public RatingView(Context context) {
        super(context);
        init(context, null);
    }

    public RatingView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context, attrs);
    }

    public RatingView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs);
    }

    private void init(Context context, AttributeSet attrs) {
        setOrientation(VERTICAL);
        LayoutInflater.from(context).inflate(R.layout.view_rating, this, true);
        
        starsContainer = findViewById(R.id.starsContainer);
        textViewRating = findViewById(R.id.textViewRating);
        
        // Khởi tạo mảng stars
        stars = new ImageView[MAX_STARS];
        for (int i = 0; i < MAX_STARS; i++) {
            stars[i] = (ImageView) starsContainer.getChildAt(i);
        }
        
        if (attrs != null) {
            TypedArray typedArray = context.obtainStyledAttributes(attrs, R.styleable.RatingView);
            rating = typedArray.getFloat(R.styleable.RatingView_rating, 0);
            isEditable = typedArray.getBoolean(R.styleable.RatingView_isEditable, false);
            showRatingText = typedArray.getBoolean(R.styleable.RatingView_showRatingText, true);
            typedArray.recycle();
        }
        
        updateRatingView();
        setupClickListeners();
    }

    private void updateRatingView() {
        // Cập nhật hiển thị sao
        for (int i = 0; i < MAX_STARS; i++) {
            if (i < Math.floor(rating)) {
                // Sao đầy
                stars[i].setImageResource(R.drawable.ic_star_filled);
            } else if (i < Math.ceil(rating) && rating % 1 != 0) {
                // Sao một nửa
                stars[i].setImageResource(R.drawable.ic_star_half);
            } else {
                // Sao rỗng
                stars[i].setImageResource(R.drawable.ic_star_outline);
            }
        }
        
        // Cập nhật text
        if (showRatingText) {
            textViewRating.setVisibility(View.VISIBLE);
            textViewRating.setText(String.format("%.1f", rating));
        } else {
            textViewRating.setVisibility(View.GONE);
        }
    }

    private void setupClickListeners() {
        if (isEditable) {
            for (int i = 0; i < MAX_STARS; i++) {
                final int position = i;
                stars[i].setOnClickListener(new OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        setRating(position + 1);
                        if (ratingChangedListener != null) {
                            ratingChangedListener.onRatingChanged(rating);
                        }
                    }
                });
            }
        }
    }

    /**
     * Đặt giá trị đánh giá
     * @param rating Giá trị đánh giá (0-5)
     */
    public void setRating(float rating) {
        if (rating < 0) {
            this.rating = 0;
        } else if (rating > MAX_STARS) {
            this.rating = MAX_STARS;
        } else {
            this.rating = rating;
        }
        updateRatingView();
    }

    /**
     * Lấy giá trị đánh giá hiện tại
     * @return Giá trị đánh giá
     */
    public float getRating() {
        return rating;
    }

    /**
     * Đặt khả năng chỉnh sửa đánh giá
     * @param editable true để cho phép chỉnh sửa, false để chỉ xem
     */
    public void setEditable(boolean editable) {
        this.isEditable = editable;
        setupClickListeners();
    }

    /**
     * Đặt hiển thị text đánh giá
     * @param show true để hiển thị, false để ẩn
     */
    public void setShowRatingText(boolean show) {
        this.showRatingText = show;
        updateRatingView();
    }

    /**
     * Đặt listener cho sự kiện thay đổi đánh giá
     * @param listener Listener
     */
    public void setOnRatingChangedListener(OnRatingChangedListener listener) {
        this.ratingChangedListener = listener;
    }
} 