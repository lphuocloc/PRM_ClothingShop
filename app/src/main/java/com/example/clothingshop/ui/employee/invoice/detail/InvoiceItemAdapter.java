package com.example.clothingshop.ui.employee.invoice.detail;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clothingshop.databinding.ItemInvoiceDetailProductBinding;
import com.example.clothingshop.domain.model.InvoiceItem;
import com.example.clothingshop.domain.model.Product;
import com.example.clothingshop.domain.model.ProductVariant;
import com.example.clothingshop.ui.common.util.ImageUtils;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class InvoiceItemAdapter extends RecyclerView.Adapter<InvoiceItemAdapter.InvoiceItemViewHolder> {

    private final List<InvoiceItem> items = new ArrayList<>();
    private final Context context;
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

    public InvoiceItemAdapter(Context context) { this.context = context; }

    public void setItems(List<InvoiceItem> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public InvoiceItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemInvoiceDetailProductBinding binding = ItemInvoiceDetailProductBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new InvoiceItemViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull InvoiceItemViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() { return items.size(); }

    class InvoiceItemViewHolder extends RecyclerView.ViewHolder {
        private final ItemInvoiceDetailProductBinding binding;
        InvoiceItemViewHolder(ItemInvoiceDetailProductBinding b) { super(b.getRoot()); this.binding = b; }
        void bind(InvoiceItem item) {
            ProductVariant variant = item.getVariant();
            Product product = item.getProduct();
            if (product != null) binding.tvProductName.setText(product.getName());
            else binding.tvProductName.setText("Sản phẩm");

            String variantInfo = "";
            if (variant != null) {
                if (variant.getColor() != null) variantInfo += "Màu: " + variant.getColor().getName();
                if (variant.getSize() != null) variantInfo += (variantInfo.isEmpty()?"":", ")+"Size: "+variant.getSize().getName();
            }
            binding.tvVariantInfo.setText(variantInfo);

            binding.tvQuantity.setText("SL: " + item.getQuantity());
            binding.tvUnitPrice.setText(item.getUnitPrice()!=null?currencyFormat.format(item.getUnitPrice().getAmount()):"0 đ");
            binding.tvTotalPrice.setText(item.getTotalPrice()!=null?currencyFormat.format(item.getTotalPrice().getAmount()):"0 đ");

            String imageUrl = null;
            if (variant!=null && variant.getImageUrl()!=null) imageUrl = variant.getImageUrl();
            else if (product!=null && product.getImageUrl()!=null) imageUrl = product.getImageUrl();
            if (imageUrl!=null) ImageUtils.loadImage(context, imageUrl, binding.ivProduct);
        }
    }
} 