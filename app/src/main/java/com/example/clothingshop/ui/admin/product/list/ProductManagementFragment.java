package com.example.clothingshop.ui.admin.product.list;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.clothingshop.databinding.FragmentProductManagementBinding;
import com.example.clothingshop.domain.model.Product;
import com.example.clothingshop.ui.admin.product.create.CreateProductActivity;
import com.example.clothingshop.ui.admin.product.edit.EditProductActivity;
import com.example.clothingshop.ui.common.fragment.BaseFragment;

public class ProductManagementFragment extends BaseFragment implements ProductManagementAdapter.ProductActionListener {

    private FragmentProductManagementBinding binding;
    private ProductManagementViewModel viewModel;
    private ProductManagementAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProductManagementBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    protected void initViews(View view) {
        adapter = new ProductManagementAdapter(requireContext(), this);
        binding.rvProducts.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvProducts.setAdapter(adapter);
    }

    @Override
    protected void setupListeners() {
        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.loadProducts());
        binding.fabAdd.setOnClickListener(v -> startActivity(new Intent(requireContext(), CreateProductActivity.class)));
    }

    @Override
    protected void observeViewModel() {
        viewModel = new ViewModelProvider(this).get(ProductManagementViewModel.class);
        viewModel.getProducts().observe(getViewLifecycleOwner(), adapter::setItems);
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), l -> binding.swipeRefresh.setRefreshing(l));
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), this::showToast);
    }

    @Override
    public void onEdit(Product product) {
        Intent intent = new Intent(requireContext(), EditProductActivity.class);
        intent.putExtra("product_id", product.getId());
        startActivity(intent);
    }

    @Override
    public void onDelete(Product product) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Xoá sản phẩm")
                .setMessage("Bạn có chắc muốn xoá?")
                .setPositiveButton("Xoá", (d,w)-> viewModel.deleteProduct(product.getId()))
                .setNegativeButton("Huỷ", null).show();
    }

    @Override
    public void onVariants(Product product) {
        Intent i = new Intent(requireContext(), com.example.clothingshop.ui.admin.variant.list.VariantManagementActivity.class);
        i.putExtra("product_id", product.getId());
        startActivity(i);
    }

    @Override
    public void onResume() {
        super.onResume();
        if(viewModel!=null) viewModel.loadProducts();
    }

    @Override
    public void onDestroyView() { super.onDestroyView(); binding=null; }
} 