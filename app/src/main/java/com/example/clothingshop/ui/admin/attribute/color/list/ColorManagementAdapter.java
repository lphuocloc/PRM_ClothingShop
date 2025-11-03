package com.example.clothingshop.ui.admin.attribute.color.list;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clothingshop.databinding.ItemColorManagementBinding;
import com.example.clothingshop.domain.model.Color;

import java.util.ArrayList;
import java.util.List;

public class ColorManagementAdapter extends RecyclerView.Adapter<ColorManagementAdapter.ColorVH> {

    public interface ColorActionListener {
        void onEdit(Color color);
        void onDelete(Color color);
    }

    private final List<Color> items = new ArrayList<>();
    private final ColorActionListener listener;
    private final Context ctx;

    public ColorManagementAdapter(Context context, ColorActionListener l){ this.ctx=context; this.listener=l; }

    public void setItems(List<Color> list){ items.clear(); if(list!=null) items.addAll(list); notifyDataSetChanged(); }

    @NonNull
    @Override
    public ColorVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemColorManagementBinding b = ItemColorManagementBinding.inflate(LayoutInflater.from(parent.getContext()), parent,false);
        return new ColorVH(b);
    }

    @Override
    public void onBindViewHolder(@NonNull ColorVH holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() { return items.size(); }

    class ColorVH extends RecyclerView.ViewHolder{
        ItemColorManagementBinding b;
        ColorVH(ItemColorManagementBinding binding){ super(binding.getRoot()); b=binding; }
        void bind(Color c){
            b.tvName.setText(c.getName());
            b.tvCode.setText(c.getCode());
            // Set preview color
            GradientDrawable drawable = new GradientDrawable();
            drawable.setColor(android.graphics.Color.parseColor(c.getCode()));
            drawable.setShape(GradientDrawable.OVAL);
            b.viewColor.setBackground(drawable);
            b.btnEdit.setOnClickListener(v -> listener.onEdit(c));
            b.btnDelete.setOnClickListener(v -> listener.onDelete(c));
        }
    }
} 