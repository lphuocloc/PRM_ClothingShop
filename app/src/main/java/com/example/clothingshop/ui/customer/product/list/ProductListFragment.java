package com.example.clothingshop.ui.customer.product.list;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.databinding.FragmentProductListBinding;
import com.example.clothingshop.data.repository.VariantRepository;
import com.example.clothingshop.domain.model.Product;
import com.example.clothingshop.ui.common.adapter.ProductAdapter;
import com.example.clothingshop.ui.common.fragment.BaseFragment;
import com.example.clothingshop.ui.customer.product.detail.ProductDetailActivity;

import java.util.ArrayList;

public class ProductListFragment extends BaseFragment {
    private static final String ARG_CATEGORY_ID = "category_id";
    private static final String ARG_CATEGORY_NAME = "category_name";

    private FragmentProductListBinding binding;
    private ProductListViewModel viewModel;
    private ProductAdapter adapter;
    private String categoryId;
    private String categoryName;
    private VariantRepository variantRepository;

    public static ProductListFragment newInstance(String categoryId, String categoryName) {
        ProductListFragment fragment = new ProductListFragment();
        Bundle args = new Bundle();
        args.putString(ARG_CATEGORY_ID, categoryId);
        args.putString(ARG_CATEGORY_NAME, categoryName);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            categoryId = getArguments().getString(ARG_CATEGORY_ID);
            categoryName = getArguments().getString(ARG_CATEGORY_NAME);
        }
        variantRepository = new VariantRepository(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProductListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    protected void initViews(View view) {
        binding.tvCategoryTitle.setText(categoryName);
        
        adapter = new ProductAdapter(product -> navigateToProductDetail(product), variantRepository);
        binding.rvProducts.setAdapter(adapter);
        
        binding.swipeRefresh.setOnRefreshListener(this::loadData);
    }

    @Override
    protected void setupListeners() {
        binding.swipeRefresh.setOnRefreshListener(this::loadData);
    }

    @Override
    protected void observeViewModel() {
        viewModel = new ViewModelProvider(this, 
                new ProductListViewModel.Factory(requireContext()))
                .get(ProductListViewModel.class);
        binding.setViewModel(viewModel);
        binding.setLifecycleOwner(getViewLifecycleOwner());
        
        viewModel.getProducts().observe(getViewLifecycleOwner(), products -> {
            adapter.updateItems(products);
            binding.swipeRefresh.setRefreshing(false);
        });
        
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (!isLoading) {
                binding.swipeRefresh.setRefreshing(false);
            }
        });
        
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), errorMsg -> {
            if (errorMsg != null && !errorMsg.isEmpty()) {
                Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show();
                binding.swipeRefresh.setRefreshing(false);
            }
        });
        
        // Tải dữ liệu khi ViewModel được thiết lập
        loadData();
    }

    private void loadData() {
        if (categoryId != null && !categoryId.isEmpty()) {
            viewModel.loadProductsByCategory(categoryId);
        } else {
            // Load tất cả sản phẩm khi không có categoryId
            viewModel.loadAllProducts();
        }
    }
    
    private void navigateToProductDetail(Product product) {
        startActivity(ProductDetailActivity.createIntent(requireContext(), product.getId()));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
} 