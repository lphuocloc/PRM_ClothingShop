package com.example.clothingshop.ui.customer.main;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.clothingshop.databinding.FragmentHomeBinding;
import com.example.clothingshop.data.repository.VariantRepository;
import com.example.clothingshop.domain.model.Category;
import com.example.clothingshop.domain.model.Product;
import com.example.clothingshop.ui.common.adapter.CategoryAdapter;
import com.example.clothingshop.ui.common.adapter.ProductAdapter;
import com.example.clothingshop.ui.common.fragment.BaseFragment;
import com.example.clothingshop.ui.customer.product.detail.ProductDetailActivity;
import com.example.clothingshop.ui.customer.product.search.ProductSearchActivity;
import com.example.clothingshop.ui.customer.product.list.ProductListActivity;

public class HomeFragment extends BaseFragment {

    private FragmentHomeBinding binding;
    private MainViewModel viewModel;
    private CategoryAdapter categoryAdapter;
    private ProductAdapter productAdapter;
    private VariantRepository variantRepository;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        variantRepository = new VariantRepository(requireContext());
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

    @Override
    protected void initViews(View view) {
        setupCategoryRecyclerView();
        setupProductRecyclerView();
        setupSwipeRefresh();
    }

    @Override
    protected void setupListeners() {
        // Xử lý khi người dùng nhấn vào nút tìm kiếm
        binding.searchBar.setOnClickListener(v -> {
            // Chuyển đến màn hình tìm kiếm
            startActivity(ProductSearchActivity.createIntent(requireContext()));
        });

        binding.textViewViewAllCategories.setOnClickListener(v -> {
            // Điều hướng đến màn hình danh sách danh mục
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).loadCategoryFragment();
            }
        });

        binding.textViewViewAllProducts.setOnClickListener(v -> {
            // Điều hướng đến màn hình danh sách tất cả sản phẩm
            startActivity(ProductListActivity.createIntent(requireContext(), "", "Tất cả sản phẩm"));
        });
    }

    @Override
    protected void observeViewModel() {
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (isLoading) {
                showLoading();
            } else {
                hideLoading();
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), this::showToast);

        viewModel.getCategories().observe(getViewLifecycleOwner(), categories -> {
            categoryAdapter.submitList(categories);
            binding.emptyViewCategories.setVisibility(
                    categories.isEmpty() ? View.VISIBLE : View.GONE
            );
        });

        viewModel.getFeaturedProducts().observe(getViewLifecycleOwner(), products -> {
            productAdapter.submitList(products);
            binding.emptyViewProducts.setVisibility(
                    products.isEmpty() ? View.VISIBLE : View.GONE
            );
        });

        if (viewModel.isLoggedIn()) {
            viewModel.getCurrentCustomer().observe(getViewLifecycleOwner(), customer -> {
                if (customer != null) {
                    String welcomeText = "Xin chào, " + customer.getFirstName();
                    binding.textViewWelcome.setText(welcomeText);
                }
            });
        }
    }

    private void setupCategoryRecyclerView() {
        categoryAdapter = new CategoryAdapter(new CategoryAdapter.OnCategoryClickListener() {
            @Override
            public void onCategoryClick(Category category) {
                // Xử lý khi người dùng nhấn vào danh mục - chuyển đến danh sách sản phẩm theo danh mục
                startActivity(ProductListActivity.createIntent(requireContext(), 
                    category.getId(), 
                    category.getName()));
            }
        });

        binding.recyclerViewCategories.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        );
        binding.recyclerViewCategories.setAdapter(categoryAdapter);
    }

    private void setupProductRecyclerView() {
        productAdapter = new ProductAdapter(new ProductAdapter.OnProductClickListener() {
            @Override
            public void onProductClick(Product product) {
                // Xử lý khi người dùng nhấn vào sản phẩm
                startActivity(ProductDetailActivity.createIntent(requireContext(), product.getId()));
            }
        }, variantRepository);

        binding.recyclerViewProducts.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.recyclerViewProducts.setAdapter(productAdapter);
    }

    private void setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener(() -> {
            viewModel.loadCategories();
            viewModel.loadFeaturedProducts();
            binding.swipeRefreshLayout.setRefreshing(false);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
} 