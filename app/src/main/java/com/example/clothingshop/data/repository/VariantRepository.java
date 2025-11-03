package com.example.clothingshop.data.repository;

import android.content.Context;

import com.example.clothingshop.data.dao.ProductVariantDao;
import com.example.clothingshop.data.dao.VariantImageDao;
import com.example.clothingshop.data.database.ClothingDatabase;
import com.example.clothingshop.data.database.DatabaseProvider;
import com.example.clothingshop.domain.model.ProductVariant;
import com.example.clothingshop.domain.model.VariantImage;
import com.example.clothingshop.domain.model.VariantWithImages;
import com.example.clothingshop.data.dao.ColorDao;
import com.example.clothingshop.data.dao.SizeDao;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class VariantRepository {
    private final ProductVariantDao variantDao;
    private final VariantImageDao variantImageDao;
    private final Executor executor;
    private final Context appContext;

    public VariantRepository(Context context) {
        ClothingDatabase database = DatabaseProvider.getInstance(context);
        variantDao = database.productVariantDao();
        variantImageDao = database.variantImageDao();
        executor = Executors.newSingleThreadExecutor();
        appContext = context;
    }

    public void getAllVariants(RepositoryCallback<List<ProductVariant>> callback) {
        executor.execute(() -> {
            try {
                List<ProductVariant> variants = variantDao.getAllProductVariants();
                enrichVariants(variants);
                callback.onSuccess(variants);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getVariantById(String id, RepositoryCallback<ProductVariant> callback) {
        executor.execute(() -> {
            try {
                ProductVariant variant = variantDao.getProductVariantById(id);
                if(variant!=null) enrichVariant(variant);
                callback.onSuccess(variant);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getVariantWithImages(String id, RepositoryCallback<VariantWithImages> callback) {
        executor.execute(() -> {
            try {
                VariantWithImages variant = variantDao.getVariantWithImages(id);
                if(variant!=null && variant.variant!=null) enrichVariant(variant.variant);
                callback.onSuccess(variant);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getVariantsByProductId(String productId, RepositoryCallback<List<ProductVariant>> callback) {
        executor.execute(() -> {
            try {
                List<ProductVariant> variants = variantDao.getVariantsByProductId(productId);
                enrichVariants(variants);
                callback.onSuccess(variants);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getVariantByAttributes(String productId, String colorId, String sizeId, RepositoryCallback<ProductVariant> callback) {
        executor.execute(() -> {
            try {
                ProductVariant variant = variantDao.getVariantByAttributes(productId, colorId, sizeId);
                if(variant!=null) enrichVariant(variant);
                callback.onSuccess(variant);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void getVariantImages(String variantId, RepositoryCallback<List<VariantImage>> callback) {
        executor.execute(() -> {
            try {
                List<VariantImage> images = variantImageDao.getImagesByVariantId(variantId);
                callback.onSuccess(images);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void insertVariant(ProductVariant variant, List<VariantImage> images, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                if (variant.getId() == null) {
                    variant.setId(UUID.randomUUID().toString());
                }
                variantDao.insert(variant);

                if (images != null && !images.isEmpty()) {
                    for (VariantImage image : images) {
                        image.setVariantId(variant.getId());
                    }
                    variantImageDao.insertAll(images);
                }

                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void updateVariant(ProductVariant variant, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                variantDao.update(variant);
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void updateVariantImages(String variantId, List<VariantImage> images, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                variantImageDao.deleteByVariantId(variantId);

                if (images != null && !images.isEmpty()) {
                    for (VariantImage image : images) {
                        image.setVariantId(variantId);
                    }
                    variantImageDao.insertAll(images);
                    // Cập nhật ImageUrl của Variant
                    try {
                        ProductVariant v = variantDao.getProductVariantById(variantId);
                        if(v!=null){
                            v.setImageUrl(images.get(0).getUrl());
                            variantDao.update(v);
                        }
                    } catch (Exception ignored) {}
                }

                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public void deleteVariant(ProductVariant variant, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                variantDao.delete(variant);
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    // Helper methods to enrich variants with Color & Size
    private void enrichVariants(List<ProductVariant> list){
        if(list==null || list.isEmpty()) return;
        ColorDao colorDao = DatabaseProvider.getInstance(appContext).colorDao();
        SizeDao sizeDao = DatabaseProvider.getInstance(appContext).sizeDao();
        for(ProductVariant v: list){
            enrichVariantInternal(v, colorDao, sizeDao);
        }
    }
    private void enrichVariant(ProductVariant v){
        if(v==null) return;
        ColorDao colorDao = DatabaseProvider.getInstance(appContext).colorDao();
        SizeDao sizeDao = DatabaseProvider.getInstance(appContext).sizeDao();
        enrichVariantInternal(v, colorDao, sizeDao);
    }
    private void enrichVariantInternal(ProductVariant v, ColorDao colorDao, SizeDao sizeDao){
        try{ if(v.getColorId()!=null) v.setColor(colorDao.getColorById(v.getColorId())); }catch(Exception ignored){}
        try{ if(v.getSizeId()!=null) v.setSize(sizeDao.getSizeById(v.getSizeId())); }catch(Exception ignored){}
    }
}