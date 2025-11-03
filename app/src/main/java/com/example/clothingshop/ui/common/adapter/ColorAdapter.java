package com.example.clothingshop.ui.common.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clothingshop.databinding.ItemColorBinding;
import com.example.clothingshop.domain.model.Color;

import java.util.List;

/**
 * Adapter hiển thị danh sách màu sắc
 */
public class ColorAdapter extends RecyclerView.Adapter<ColorAdapter.ColorViewHolder> {
    private List<Color> colors;
    private final ColorClickListener listener;
    private String selectedColorId;

    /**
     * Khởi tạo ColorAdapter
     * @param colors Danh sách màu sắc
     * @param listener Listener xử lý sự kiện click
     */
    public ColorAdapter(List<Color> colors, ColorClickListener listener) {
        this.colors = colors;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ColorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemColorBinding binding = ItemColorBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ColorViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ColorViewHolder holder, int position) {
        Color color = colors.get(position);
        holder.bind(color);
    }

    @Override
    public int getItemCount() {
        return colors.size();
    }

    /**
     * Cập nhật danh sách màu sắc
     * @param newColors Danh sách màu sắc mới
     */
    public void updateColors(List<Color> newColors) {
        this.colors = newColors;
        notifyDataSetChanged();
    }
    
    /**
     * Cập nhật danh sách màu sắc (phương thức thay thế)
     * @param newColors Danh sách màu sắc mới
     */
    public void updateData(List<Color> newColors) {
        this.colors = newColors;
        notifyDataSetChanged();
    }

    /**
     * Chọn một màu sắc
     * @param colorId ID của màu sắc được chọn
     */
    public void selectColor(String colorId) {
        String oldSelectedId = selectedColorId;
        selectedColorId = colorId;

        // Cập nhật UI cho màu cũ và màu mới
        if (oldSelectedId != null) {
            for (int i = 0; i < colors.size(); i++) {
                if (oldSelectedId.equals(colors.get(i).getId())) {
                    notifyItemChanged(i);
                    break;
                }
            }
        }

        if (selectedColorId != null) {
            for (int i = 0; i < colors.size(); i++) {
                if (selectedColorId.equals(colors.get(i).getId())) {
                    notifyItemChanged(i);
                    break;
                }
            }
        }
    }

    /**
     * Lấy ID của màu sắc đang được chọn
     * @return ID của màu sắc đang được chọn
     */
    public String getSelectedColorId() {
        return selectedColorId;
    }

    /**
     * Đặt màu được chọn
     * @param color Màu được chọn
     */
    public void setSelectedColor(Color color) {
        if (color != null) {
            selectColor(color.getId());
        }
    }

    /**
     * Lấy danh sách màu sắc
     * @return Danh sách màu sắc
     */
    public List<Color> getColors() {
        return colors;
    }

    /**
     * ViewHolder cho màu sắc
     */
    class ColorViewHolder extends RecyclerView.ViewHolder {
        private final ItemColorBinding binding;

        ColorViewHolder(ItemColorBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Color color) {
            binding.setColor(color);
            binding.setClickListener(listener);
            
            // Kiểm tra xem màu này có được chọn không
            boolean isSelected = color.getId().equals(selectedColorId);
            binding.setSelected(isSelected);
            
            // Đặt màu cho view
            if (color.getCode() != null && !color.getCode().isEmpty()) {
                binding.viewColor.setBackgroundColor(android.graphics.Color.parseColor(color.getCode()));
            } else {
                binding.viewColor.setBackgroundColor(android.graphics.Color.WHITE);
            }
            
            // Đặt tên màu
            binding.tvColorName.setText(color.getName());
            
            binding.executePendingBindings();
        }
    }

    /**
     * Interface xử lý sự kiện click vào màu sắc
     */
    public interface ColorClickListener {
        void onColorClick(Color color);
    }
} 