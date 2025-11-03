package com.example.clothingshop.ui.admin.variant.list;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clothingshop.databinding.ItemVariantManagementBinding;
import com.example.clothingshop.domain.model.ProductVariant;
import com.example.clothingshop.ui.common.util.ImageUtils;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class VariantManagementAdapter extends RecyclerView.Adapter<VariantManagementAdapter.VariantVH> {

    public interface VariantActionListener{
        void onEdit(ProductVariant variant);
        void onDelete(ProductVariant variant);
    }

    private final List<ProductVariant> items = new ArrayList<>();
    private final VariantActionListener listener;
    private final Context ctx;
    private final NumberFormat currencyFmt = NumberFormat.getCurrencyInstance(new Locale("vi","VN"));

    public VariantManagementAdapter(Context ctx, VariantActionListener l){ this.ctx=ctx; this.listener=l; }

    public void setItems(List<ProductVariant> list){ items.clear(); if(list!=null) items.addAll(list); notifyDataSetChanged(); }

    @NonNull @Override
    public VariantVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemVariantManagementBinding b = ItemVariantManagementBinding.inflate(LayoutInflater.from(parent.getContext()), parent,false);
        return new VariantVH(b);
    }

    @Override public void onBindViewHolder(@NonNull VariantVH holder, int position) { holder.bind(items.get(position)); }

    @Override public int getItemCount(){ return items.size(); }

    class VariantVH extends RecyclerView.ViewHolder{
        ItemVariantManagementBinding b;
        VariantVH(ItemVariantManagementBinding binding){ super(binding.getRoot()); b=binding; }
        void bind(ProductVariant v){
            b.tvColorSize.setText(v.getColorName()+" / "+v.getSizeName());
            if(v.getPrice()!=null) b.tvPrice.setText(currencyFmt.format(v.getPrice().getAmount()));
            b.tvStock.setText("Kho: "+v.getQuantityInStock());
            ImageUtils.loadImage(ctx, v.getImageUrl(), b.ivThumb);
            b.btnEdit.setOnClickListener(view-> listener.onEdit(v));
            b.btnDelete.setOnClickListener(view-> listener.onDelete(v));
        }
    }
} 