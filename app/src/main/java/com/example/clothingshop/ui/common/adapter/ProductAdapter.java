package com.example.clothingshop.ui.common.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clothingshop.R;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.data.repository.VariantRepository;
import com.example.clothingshop.domain.model.Money;
import com.example.clothingshop.domain.model.Product;
import com.example.clothingshop.domain.model.ProductVariant;
import com.example.clothingshop.ui.common.util.ImageUtils;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Adapter để hiển thị danh sách sản phẩm
 */
public class ProductAdapter extends ListAdapter<Product, ProductAdapter.ProductViewHolder> {

    private final OnProductClickListener listener;
    private final VariantRepository variantRepository;

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    public ProductAdapter(OnProductClickListener listener, VariantRepository variantRepository) {
        super(new ProductDiffCallback());
        this.listener = listener;
        this.variantRepository = variantRepository;
    }
    
    /**
     * Cập nhật danh sách sản phẩm
     * @param products Danh sách sản phẩm mới
     */
    public void updateItems(List<Product> products) {
        submitList(products);
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view, variantRepository);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = getItem(position);
        holder.bind(product, listener);
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        private final ImageView imageViewProduct;
        private final TextView textViewProductName;
        private final TextView textViewProductPrice;
        private final TextView textViewProductCategory;
        private final VariantRepository variantRepository;

        public ProductViewHolder(@NonNull View itemView, VariantRepository variantRepository) {
            super(itemView);
            imageViewProduct = itemView.findViewById(R.id.imageViewProduct);
            textViewProductName = itemView.findViewById(R.id.textViewProductName);
            textViewProductPrice = itemView.findViewById(R.id.textViewProductPrice);
            textViewProductCategory = itemView.findViewById(R.id.textViewProductCategory);
            this.variantRepository = variantRepository;
        }

        public void bind(Product product, OnProductClickListener listener) {
            textViewProductName.setText(product.getName());
            
            // Tạm thời hiển thị "Đang tải..."
            textViewProductPrice.setText(R.string.loading);
            
            // Lấy danh sách biến thể của sản phẩm
            variantRepository.getVariantsByProductId(product.getId(), new RepositoryCallback<List<ProductVariant>>() {
                @Override
                public void onSuccess(List<ProductVariant> variants) {
                    if (variants == null || variants.isEmpty()) {
                        // Không có biến thể, hiển thị "Liên hệ"
                        textViewProductPrice.setText(R.string.price_not_available);
                    } else {
                        // Tìm giá thấp nhất
                        BigDecimal lowestPrice = null;
                        for (ProductVariant variant : variants) {
                            Money price = variant.getPrice();
                            if (price != null && price.getAmount() != null) {
                                if (lowestPrice == null || price.getAmount().compareTo(lowestPrice) < 0) {
                                    lowestPrice = price.getAmount();
                                }
                            }
                        }

                        if (lowestPrice != null) {
                            // Format giá tiền theo định dạng VNĐ
                            NumberFormat currencyFormatter = NumberFormat.getNumberInstance(new Locale("vi", "VN"));
                            String formattedPrice = currencyFormatter.format(lowestPrice) + " " + variants.get(0).getPrice().getCurrency();
                            textViewProductPrice.setText(formattedPrice);
                        } else {
                            // Không có thông tin giá hợp lệ
                            textViewProductPrice.setText(R.string.price_not_available);
                        }
                    }
                }

                @Override
                public void onError(String message) {
                    // Xử lý lỗi, hiển thị "Liên hệ"
            textViewProductPrice.setText(R.string.price_not_available);
                }
            });
            
            // Hiện tại không có thông tin danh mục trong lớp Product
            // Chỉ hiển thị ID danh mục nếu có
            if (product.getCategoryId() != null && !product.getCategoryId().isEmpty()) {
                textViewProductCategory.setText(product.getName());
                textViewProductCategory.setVisibility(View.VISIBLE);
            } else {
                textViewProductCategory.setVisibility(View.GONE);
            }
            
            // Hiển thị hình ảnh sản phẩm nếu có
            if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                ImageUtils.loadImage(imageViewProduct.getContext(), product.getImageUrl(), imageViewProduct);
            } else {
            imageViewProduct.setImageResource(R.drawable.placeholder_product);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onProductClick(product);
                }
            });
        }
    }

    static class ProductDiffCallback extends DiffUtil.ItemCallback<Product> {
        @Override
        public boolean areItemsTheSame(@NonNull Product oldItem, @NonNull Product newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Product oldItem, @NonNull Product newItem) {
            return oldItem.getName().equals(newItem.getName()) &&
                   oldItem.getDescription().equals(newItem.getDescription());
        }
    }
} 