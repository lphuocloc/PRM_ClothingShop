package com.example.clothingshop.ui.common.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clothingshop.R;
import com.example.clothingshop.ui.common.util.ImageUtils;

/**
 * Adapter để hiển thị danh sách hình ảnh
 */
public class ImageAdapter extends ListAdapter<String, ImageAdapter.ImageViewHolder> {

    private final OnImageClickListener listener;

    public interface OnImageClickListener {
        void onImageClick(String imageUrl, int position);
    }

    public ImageAdapter(OnImageClickListener listener) {
        super(new ImageDiffCallback());
        this.listener = listener;
    }

    @NonNull
    @Override
    public ImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_image, parent, false);
        return new ImageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ImageViewHolder holder, int position) {
        String imageUrl = getItem(position);
        holder.bind(imageUrl, position, listener);
    }

    static class ImageViewHolder extends RecyclerView.ViewHolder {
        private final ImageView imageView;

        public ImageViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageView);
        }

        public void bind(String imageUrl, int position, OnImageClickListener listener) {
            if (imageUrl != null && !imageUrl.isEmpty()) {
                ImageUtils.loadImage(itemView.getContext(), imageUrl, imageView);
            } else {
                imageView.setImageResource(R.drawable.placeholder_image);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onImageClick(imageUrl, position);
                }
            });
        }
    }

    static class ImageDiffCallback extends DiffUtil.ItemCallback<String> {
        @Override
        public boolean areItemsTheSame(@NonNull String oldItem, @NonNull String newItem) {
            return oldItem.equals(newItem);
        }

        @Override
        public boolean areContentsTheSame(@NonNull String oldItem, @NonNull String newItem) {
            return oldItem.equals(newItem);
        }
    }
} 