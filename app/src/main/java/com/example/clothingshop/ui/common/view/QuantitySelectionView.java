package com.example.clothingshop.ui.common.view;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.example.clothingshop.R;

/**
 * View tùy chỉnh để chọn số lượng sản phẩm với nút tăng/giảm
 */
public class QuantitySelectionView extends LinearLayout {

    private ImageButton buttonDecrease;
    private ImageButton buttonIncrease;
    private TextView textViewQuantity;

    private int minQuantity = 1;
    private int maxQuantity = 99;
    private int currentQuantity = 1;
    private OnQuantityChangedListener quantityChangedListener;
    private OnClickListener onIncreaseClickListener;
    private OnClickListener onDecreaseClickListener;

    public interface OnQuantityChangedListener {
        void onQuantityChanged(int quantity);
    }

    public QuantitySelectionView(Context context) {
        super(context);
        init(context, null);
    }

    public QuantitySelectionView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context, attrs);
    }

    public QuantitySelectionView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs);
    }

    private void init(Context context, AttributeSet attrs) {
        LayoutInflater.from(context).inflate(R.layout.view_quantity_selection, this, true);

        buttonDecrease = findViewById(R.id.buttonDecrease);
        buttonIncrease = findViewById(R.id.buttonIncrease);
        textViewQuantity = findViewById(R.id.textViewQuantity);

        if (attrs != null) {
            TypedArray typedArray = context.obtainStyledAttributes(attrs, R.styleable.QuantitySelectionView);
            minQuantity = typedArray.getInt(R.styleable.QuantitySelectionView_minQuantity, minQuantity);
            maxQuantity = typedArray.getInt(R.styleable.QuantitySelectionView_maxQuantity, maxQuantity);
            currentQuantity = typedArray.getInt(R.styleable.QuantitySelectionView_initialQuantity, currentQuantity);
            typedArray.recycle();
        }

        updateQuantityText();
        updateButtonStates();

        buttonDecrease.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (onDecreaseClickListener != null) {
                    onDecreaseClickListener.onClick(v);
                } else {
                    decreaseQuantity();
                }
            }
        });

        buttonIncrease.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (onIncreaseClickListener != null) {
                    onIncreaseClickListener.onClick(v);
                } else {
                    increaseQuantity();
                }
            }
        });
    }

    private void decreaseQuantity() {
        if (currentQuantity > minQuantity) {
            currentQuantity--;
            updateQuantityText();
            updateButtonStates();
            notifyQuantityChanged();
        }
    }

    private void increaseQuantity() {
        if (currentQuantity < maxQuantity) {
            currentQuantity++;
            updateQuantityText();
            updateButtonStates();
            notifyQuantityChanged();
        }
    }

    private void updateQuantityText() {
        textViewQuantity.setText(String.valueOf(currentQuantity));
    }

    private void updateButtonStates() {
        buttonDecrease.setEnabled(currentQuantity > minQuantity);
        buttonIncrease.setEnabled(currentQuantity < maxQuantity);
    }

    private void notifyQuantityChanged() {
        if (quantityChangedListener != null) {
            quantityChangedListener.onQuantityChanged(currentQuantity);
        }
    }

    /**
     * Đặt số lượng hiện tại
     * @param quantity Số lượng mới
     */
    public void setQuantity(int quantity) {
        if (quantity >= minQuantity && quantity <= maxQuantity) {
            currentQuantity = quantity;
            updateQuantityText();
            updateButtonStates();
        }
    }

    /**
     * Lấy số lượng hiện tại
     * @return Số lượng hiện tại
     */
    public int getQuantity() {
        return currentQuantity;
    }

    /**
     * Đặt số lượng tối thiểu
     * @param minQuantity Số lượng tối thiểu
     */
    public void setMinQuantity(int minQuantity) {
        this.minQuantity = minQuantity;
        if (currentQuantity < minQuantity) {
            currentQuantity = minQuantity;
            updateQuantityText();
            notifyQuantityChanged();
        }
        updateButtonStates();
    }

    /**
     * Đặt số lượng tối đa
     * @param maxQuantity Số lượng tối đa
     */
    public void setMaxQuantity(int maxQuantity) {
        this.maxQuantity = maxQuantity;
        if (currentQuantity > maxQuantity) {
            currentQuantity = maxQuantity;
            updateQuantityText();
            notifyQuantityChanged();
        }
        updateButtonStates();
    }

    /**
     * Đặt listener cho sự kiện thay đổi số lượng
     * @param listener Listener
     */
    public void setOnQuantityChangedListener(OnQuantityChangedListener listener) {
        this.quantityChangedListener = listener;
    }
    
    /**
     * Đặt listener cho nút tăng số lượng
     * @param listener Listener
     */
    public void setOnIncreaseClickListener(OnClickListener listener) {
        this.onIncreaseClickListener = listener;
    }
    
    /**
     * Đặt listener cho nút giảm số lượng
     * @param listener Listener
     */
    public void setOnDecreaseClickListener(OnClickListener listener) {
        this.onDecreaseClickListener = listener;
    }
} 