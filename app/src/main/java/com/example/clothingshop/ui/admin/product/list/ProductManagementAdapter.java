package com.example.clothingshop.ui.admin.product.list;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clothingshop.databinding.ItemProductManagementBinding;
import com.example.clothingshop.domain.model.Product;
import com.example.clothingshop.ui.common.util.ImageUtils;
import com.example.clothingshop.data.repository.CategoryRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.domain.model.Category;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductManagementAdapter extends RecyclerView.Adapter<ProductManagementAdapter.ProductVH> {

    public interface ProductActionListener {
        void onEdit(Product product);
        void onDelete(Product product);
        void onVariants(Product product);
    }

    private final List<Product> items = new ArrayList<>();
    private final ProductActionListener listener;
    private final Context context;
    private final NumberFormat currencyFmt = NumberFormat.getCurrencyInstance(new Locale("vi","VN"));
    private final java.util.Map<String,String> categoryMap = new java.util.HashMap<>();

    public ProductManagementAdapter(Context ctx, ProductActionListener l){
        this.context=ctx; this.listener=l;
        // Tải tất cả category 1 lần
        new CategoryRepository(ctx).getAllCategories(new RepositoryCallback<java.util.List<Category>>() {
            @Override public void onSuccess(java.util.List<Category> result) {
                for(Category c: result){ categoryMap.put(c.getId(), c.getName()); }
                notifyDataSetChanged();
            }
            @Override public void onError(String message) { }
        });
    }

    public void setItems(List<Product> list){
        items.clear();
        if(list!=null) items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull @Override
    public ProductVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemProductManagementBinding b = ItemProductManagementBinding.inflate(LayoutInflater.from(parent.getContext()), parent,false);
        return new ProductVH(b);
    }

    @Override public void onBindViewHolder(@NonNull ProductVH holder, int position) {
        holder.bind(items.get(position));
    }

    @Override public int getItemCount() { return items.size(); }

    class ProductVH extends RecyclerView.ViewHolder {
        ItemProductManagementBinding b;
        ProductVH(ItemProductManagementBinding binding){ super(binding.getRoot()); this.b=binding= binding; }
        void bind(Product p){
            b.tvName.setText(p.getName());
            b.tvPrice.setVisibility(View.GONE);
            ImageUtils.loadImage(context, p.getImageUrl(), b.ivThumb);
            b.btnEdit.setOnClickListener(v-> listener.onEdit(p));
            b.btnDelete.setOnClickListener(v-> listener.onDelete(p));
            b.getRoot().setOnClickListener(v-> listener.onVariants(p));
            b.tvCategory.setText(categoryMap.getOrDefault(p.getCategoryId(),"Danh mục"));
        }
    }
} 