package com.example.clothingshop.data.repository;

import android.content.Context;

import com.example.clothingshop.data.dao.ColorDao;
import com.example.clothingshop.data.dao.ProductDao;
import com.example.clothingshop.data.dao.ProductImageDao;
import com.example.clothingshop.data.dao.SizeDao;
import com.example.clothingshop.data.database.ClothingDatabase;
import com.example.clothingshop.data.database.DatabaseProvider;
import com.example.clothingshop.domain.model.Product;
import com.example.clothingshop.domain.model.ProductImage;
import com.example.clothingshop.domain.model.ProductWithVariants;
import com.example.clothingshop.domain.model.ProductVariant;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class ProductRepository {
    private final ProductDao productDao;
    private final ProductImageDao productImageDao;
    private final Executor executor;
    private final Context appContext;

    public ProductRepository(Context context) {
        ClothingDatabase database = DatabaseProvider.getInstance(context);
        productDao = database.productDao();
        productImageDao = database.productImageDao();
        executor = Executors.newSingleThreadExecutor();
        appContext = context;
    }

    public void getAllProducts(RepositoryCallback<List<Product>> callback) {
        executor.execute(() -> {
            try {
                List<Product> products = productDao.getAllProducts();
                callback.onSuccess(products);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getFeaturedProducts(RepositoryCallback<List<Product>> callback) {
        executor.execute(() -> {
            try {
                // Tạm thời lấy 5 sản phẩm đầu tiên làm sản phẩm nổi bật
                List<Product> allProducts = productDao.getAllProducts();
                List<Product> featuredProducts = new ArrayList<>();
                
                int featuredCount = Math.min(5, allProducts.size());
                for (int i = 0; i < featuredCount; i++) {
                    featuredProducts.add(allProducts.get(i));
                }
                
                callback.onSuccess(featuredProducts);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getProductById(String id, RepositoryCallback<Product> callback) {
        executor.execute(() -> {
            try {
                Product product = productDao.getProductById(id);
                callback.onSuccess(product);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getProductWithVariants(String id, RepositoryCallback<ProductWithVariants> callback) {
        executor.execute(() -> {
            try {
                ProductWithVariants product = productDao.getProductWithVariants(id);
                if(product!=null && product.variants!=null && !product.variants.isEmpty()){
                    ColorDao colorDao = DatabaseProvider.getInstance(appContext).colorDao();
                    SizeDao sizeDao = DatabaseProvider.getInstance(appContext).sizeDao();
                    for(ProductVariant v: product.variants){
                        try{ if(v.getColorId()!=null) v.setColor(colorDao.getColorById(v.getColorId())); }catch(Exception ignored){}
                        try{ if(v.getSizeId()!=null) v.setSize(sizeDao.getSizeById(v.getSizeId())); }catch(Exception ignored){}
                    }
                }
                callback.onSuccess(product);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getProductsByCategoryId(String categoryId, RepositoryCallback<List<Product>> callback) {
        executor.execute(() -> {
            try {
                List<Product> products = productDao.getProductsByCategoryId(categoryId);
                callback.onSuccess(products);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void searchProducts(String query, RepositoryCallback<List<Product>> callback) {
        executor.execute(() -> {
            try {
                List<Product> products = productDao.searchProducts(query);
                callback.onSuccess(products);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getProductImages(String productId, RepositoryCallback<List<ProductImage>> callback) {
        executor.execute(() -> {
            try {
                List<ProductImage> images = productImageDao.getImagesByProductId(productId);
                callback.onSuccess(images);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void insertProduct(Product product, List<ProductImage> images, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                if (product.getId() == null) {
                    product.setId(UUID.randomUUID().toString());
                }
                productDao.insert(product);

                if (images != null && !images.isEmpty()) {
                    for (ProductImage image : images) {
                        image.setProductId(product.getId());
                    }
                    productImageDao.insertAll(images);
                }

                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void updateProduct(Product product, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                productDao.update(product);
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void updateProductImages(String productId, List<ProductImage> images, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                productImageDao.deleteByProductId(productId);

                if (images != null && !images.isEmpty()) {
                    for (ProductImage image : images) {
                        image.setProductId(productId);
                    }
                    productImageDao.insertAll(images);
                    // Cập nhật trường ImageUrl trong bảng Products
                    try {
                        Product prod = productDao.getProductById(productId);
                        if(prod!=null){
                            prod.setImageUrl(images.get(0).getUrl());
                            productDao.update(prod);
                        }
                    } catch (Exception ignored) {}
                }

                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void deleteProduct(Product product, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                productDao.delete(product);
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }
}