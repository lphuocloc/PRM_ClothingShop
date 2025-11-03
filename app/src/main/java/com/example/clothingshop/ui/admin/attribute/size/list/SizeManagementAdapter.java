package com.example.clothingshop.ui.admin.attribute.size.list;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clothingshop.databinding.ItemSizeManagementBinding;
import com.example.clothingshop.domain.model.Size;

import java.util.ArrayList;
import java.util.List;

public class SizeManagementAdapter extends RecyclerView.Adapter<SizeManagementAdapter.SizeVH> {

    public interface SizeActionListener{
        void onEdit(Size size);
        void onDelete(Size size);
    }

    private final List<Size> items = new ArrayList<>();
    private final SizeActionListener listener;
    private final Context ctx;

    public SizeManagementAdapter(Context context, SizeActionListener l){ this.ctx=context; this.listener=l; }

    public void setItems(List<Size> list){ items.clear(); if(list!=null) items.addAll(list); notifyDataSetChanged(); }

    @NonNull @Override
    public SizeVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        ItemSizeManagementBinding b = ItemSizeManagementBinding.inflate(LayoutInflater.from(parent.getContext()), parent,false);
        return new SizeVH(b);
    }

    @Override public void onBindViewHolder(@NonNull SizeVH holder, int position){ holder.bind(items.get(position)); }

    @Override public int getItemCount(){ return items.size(); }

    class SizeVH extends RecyclerView.ViewHolder{
        ItemSizeManagementBinding b;
        SizeVH(ItemSizeManagementBinding binding){ super(binding.getRoot()); b=binding; }
        void bind(Size s){
            b.tvName.setText(s.getName());
            b.btnEdit.setOnClickListener(v -> listener.onEdit(s));
            b.btnDelete.setOnClickListener(v -> listener.onDelete(s));
        }
    }
} 