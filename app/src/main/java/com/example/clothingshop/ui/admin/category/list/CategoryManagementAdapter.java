package com.example.clothingshop.ui.admin.category.list;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clothingshop.databinding.ItemCategoryManagementBinding;
import com.example.clothingshop.domain.model.Category;
import com.example.clothingshop.ui.common.util.ImageUtils;

import java.util.ArrayList;
import java.util.List;

public class CategoryManagementAdapter extends RecyclerView.Adapter<CategoryManagementAdapter.CategoryVH> {

    public interface CategoryActionListener{
        void onEdit(Category category);
        void onDelete(Category category);
    }

    private final List<Category> items = new ArrayList<>();
    private final CategoryActionListener listener;
    private final Context ctx;

    public CategoryManagementAdapter(Context context, CategoryActionListener l){ this.ctx=context; this.listener=l; }

    public void setItems(List<Category> list){ items.clear(); if(list!=null) items.addAll(list); notifyDataSetChanged(); }

    @NonNull @Override
    public CategoryVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCategoryManagementBinding b = ItemCategoryManagementBinding.inflate(LayoutInflater.from(parent.getContext()), parent,false);
        return new CategoryVH(b);
    }

    @Override public void onBindViewHolder(@NonNull CategoryVH holder, int position) { holder.bind(items.get(position)); }

    @Override public int getItemCount(){ return items.size(); }

    class CategoryVH extends RecyclerView.ViewHolder{
        ItemCategoryManagementBinding b;
        CategoryVH(ItemCategoryManagementBinding binding){ super(binding.getRoot()); b=binding; }
        void bind(Category c){
            b.tvName.setText(c.getName());
            b.tvDesc.setText(c.getDescription());
            ImageUtils.loadImage(ctx, c.getImageUrl(), b.ivThumb);
            b.btnEdit.setOnClickListener(v -> listener.onEdit(c));
            b.btnDelete.setOnClickListener(v -> listener.onDelete(c));
        }
    }
} 