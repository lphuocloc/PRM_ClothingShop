package com.example.clothingshop.ui.common.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clothingshop.databinding.ItemSizeBinding;
import com.example.clothingshop.domain.model.Size;

import java.util.List;

/**
 * Adapter hiển thị danh sách kích cỡ
 */
public class SizeAdapter extends RecyclerView.Adapter<SizeAdapter.SizeViewHolder> {
    private List<Size> sizes;
    private final SizeClickListener listener;
    private String selectedSizeId;

    /**
     * Khởi tạo SizeAdapter
     * @param sizes Danh sách kích cỡ
     * @param listener Listener xử lý sự kiện click
     */
    public SizeAdapter(List<Size> sizes, SizeClickListener listener) {
        this.sizes = sizes;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SizeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSizeBinding binding = ItemSizeBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new SizeViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SizeViewHolder holder, int position) {
        Size size = sizes.get(position);
        holder.bind(size);
    }

    @Override
    public int getItemCount() {
        return sizes.size();
    }

    /**
     * Cập nhật danh sách kích cỡ
     * @param newSizes Danh sách kích cỡ mới
     */
    public void updateSizes(List<Size> newSizes) {
        this.sizes = newSizes;
        notifyDataSetChanged();
    }
    
    /**
     * Cập nhật danh sách kích cỡ (phương thức thay thế)
     * @param newSizes Danh sách kích cỡ mới
     */
    public void updateData(List<Size> newSizes) {
        this.sizes = newSizes;
        notifyDataSetChanged();
    }

    /**
     * Chọn một kích cỡ
     * @param sizeId ID của kích cỡ được chọn
     */
    public void selectSize(String sizeId) {
        String oldSelectedId = selectedSizeId;
        selectedSizeId = sizeId;

        // Cập nhật UI cho kích cỡ cũ và kích cỡ mới
        if (oldSelectedId != null) {
            for (int i = 0; i < sizes.size(); i++) {
                if (oldSelectedId.equals(sizes.get(i).getId())) {
                    notifyItemChanged(i);
                    break;
                }
            }
        }

        if (selectedSizeId != null) {
            for (int i = 0; i < sizes.size(); i++) {
                if (selectedSizeId.equals(sizes.get(i).getId())) {
                    notifyItemChanged(i);
                    break;
                }
            }
        }
    }

    /**
     * Lấy ID của kích cỡ đang được chọn
     * @return ID của kích cỡ đang được chọn
     */
    public String getSelectedSizeId() {
        return selectedSizeId;
    }

    /**
     * Đặt size được chọn
     * @param size Size được chọn
     */
    public void setSelectedSize(Size size) {
        if (size != null) {
            selectSize(size.getId());
        }
    }

    /**
     * Lấy danh sách sizes
     * @return Danh sách sizes
     */
    public List<Size> getSizes() {
        return sizes;
    }

    /**
     * ViewHolder cho kích cỡ
     */
    class SizeViewHolder extends RecyclerView.ViewHolder {
        private final ItemSizeBinding binding;

        SizeViewHolder(ItemSizeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Size size) {
            binding.setSize(size);
            binding.setClickListener(listener);
            
            // Kiểm tra xem kích cỡ này có được chọn không
            boolean isSelected = size.getId().equals(selectedSizeId);
            binding.setSelected(isSelected);
            
            // Đặt tên kích cỡ
            binding.tvSizeName.setText(size.getName());
            
            binding.executePendingBindings();
        }
    }

    /**
     * Interface xử lý sự kiện click vào kích cỡ
     */
    public interface SizeClickListener {
        void onSizeClick(Size size);
    }
} 