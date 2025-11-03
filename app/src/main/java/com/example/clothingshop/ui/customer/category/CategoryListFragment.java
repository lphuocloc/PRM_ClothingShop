package com.example.clothingshop.ui.customer.category;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.clothingshop.databinding.FragmentCategoryListBinding;
import com.example.clothingshop.data.repository.VariantRepository;
import com.example.clothingshop.domain.model.Category;
import com.example.clothingshop.domain.model.Product;
import com.example.clothingshop.ui.common.adapter.CategoryAdapter;
import com.example.clothingshop.ui.common.adapter.ProductAdapter;
import com.example.clothingshop.ui.common.fragment.BaseFragment;
import com.example.clothingshop.ui.common.fragment.LoadingFragment;
import com.example.clothingshop.ui.customer.main.MainActivity;
import com.example.clothingshop.ui.customer.product.detail.ProductDetailActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class CategoryListFragment extends BaseFragment {

    private FragmentCategoryListBinding binding;
    private CategoryViewModel viewModel;
    private CategoryAdapter categoryAdapter;
    private ProductAdapter productAdapter;
    private LoadingFragment loadingFragment;
    private VariantRepository variantRepository;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCategoryListBinding.inflate(inflater, container, false);
        
        // Khởi tạo ViewModel ngay trong onCreateView để đảm bảo có sẵn khi observeViewModel được gọi
        try {
            viewModel = new ViewModelProvider(requireActivity()).get(CategoryViewModel.class);
        } catch (Exception e) {
            // Fallback: tạo ViewModel với fragment scope nếu activity scope không hoạt động
            viewModel = new ViewModelProvider(this).get(CategoryViewModel.class);
        }
        
        // Tạo LoadingFragment mới thay vì sử dụng singleton
        loadingFragment = new LoadingFragment();
        loadingFragment.setCancelable(false);
        
        // Khởi tạo variantRepository
        variantRepository = new VariantRepository(requireContext());
        
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

    @Override
    protected void initViews(View view) {
        setupToolbar();
        setupCategoryRecyclerView();
        setupProductRecyclerView();
        setupSwipeRefresh();
    }

    @Override
    protected void setupListeners() {
        // Navigation click được setup trong setupToolbar()
    }

    private void setupToolbar() {
        if (binding == null || binding.toolbar == null) return;
        
        // Setup navigation click listener
        binding.toolbar.setNavigationOnClickListener(v -> {
            // Navigate back to home fragment
            if (getActivity() instanceof MainActivity) {
                MainActivity mainActivity = (MainActivity) getActivity();
                // Sử dụng BottomNavigationView để chuyển về home
                BottomNavigationView bottomNav = 
                    mainActivity.findViewById(com.example.clothingshop.R.id.bottomNavigation);
                if (bottomNav != null) {
                    bottomNav.setSelectedItemId(com.example.clothingshop.R.id.navigation_home);
                }
            }
        });
    }

    @Override
    protected void observeViewModel() {
        // Kiểm tra ViewModel trước khi observe
        if (viewModel == null) {
            showToast("Lỗi khởi tạo ViewModel");
            return;
        }
        
        // Theo dõi trạng thái loading - chỉ dùng một cách duy nhất
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (isLoading != null) {
                if (isLoading) {
                    showLoading();
                } else {
                    hideLoading();
                }
                
                // Cập nhật SwipeRefreshLayout
                if (binding != null && binding.swipeRefreshLayout != null) {
                    binding.swipeRefreshLayout.setRefreshing(isLoading);
                }
            }
        });

        // Theo dõi thông báo lỗi
        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                showToast(error);
                // Đảm bảo hide loading khi có lỗi - nhưng không conflict với isLoading observer
                // Chỉ cần clear error, loading sẽ được handle bởi isLoading observer
            }
        });

        // Theo dõi danh sách danh mục
        viewModel.getCategories().observe(getViewLifecycleOwner(), categories -> {
            if (categoryAdapter != null) {
                categoryAdapter.submitList(categories);
                toggleEmptyCategoryView(categories == null || categories.isEmpty());
            }
        });

        // Theo dõi danh mục được chọn
        viewModel.getSelectedCategory().observe(getViewLifecycleOwner(), category -> {
            if (category != null && binding != null) {
                binding.textViewCategoryName.setText(category.getName());
                binding.textViewCategoryDescription.setText(category.getDescription());
            }
        });

        // Theo dõi danh sách sản phẩm theo danh mục
        viewModel.getProducts().observe(getViewLifecycleOwner(), products -> {
            if (productAdapter != null) {
                productAdapter.submitList(products);
                toggleEmptyProductView(products == null || products.isEmpty());
            }
            
            // KHÔNG tự động hide loading ở đây nữa vì đã có isLoading observer xử lý
            // Điều này tránh conflict và race condition
        });
    }

    private void setupCategoryRecyclerView() {
        if (binding == null) return;
        
        categoryAdapter = new CategoryAdapter(category -> {
            // Khi người dùng chọn một danh mục
            if (viewModel != null) {
                viewModel.selectCategory(category);
            }
        });

        binding.recyclerViewCategories.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        );
        binding.recyclerViewCategories.setAdapter(categoryAdapter);
    }

    private void setupProductRecyclerView() {
        if (binding == null) return;
        
        productAdapter = new ProductAdapter(product -> {
            // Khi người dùng chọn một sản phẩm
            startActivity(ProductDetailActivity.createIntent(requireContext(), product.getId()));
        }, variantRepository);

        binding.recyclerViewProducts.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.recyclerViewProducts.setAdapter(productAdapter);
    }

    private void setupSwipeRefresh() {
        if (binding == null || viewModel == null) return;
        
        binding.swipeRefreshLayout.setOnRefreshListener(() -> {
            viewModel.loadCategories();

            binding.swipeRefreshLayout.setRefreshing(false);
        });
    }

    private void toggleEmptyCategoryView(boolean isEmpty) {
        if (binding == null) return;
        
        binding.recyclerViewCategories.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        binding.textViewNoCategoriesFound.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
    }

    private void toggleEmptyProductView(boolean isEmpty) {
        if (binding == null) return;
        
        binding.recyclerViewProducts.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        binding.textViewNoProductsFound.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
    }

    @Override
    public void showLoading() {
        try {
            if (loadingFragment != null && getChildFragmentManager() != null) {
                loadingFragment.showSafely(getChildFragmentManager(), "LoadingFragment");
            }
        } catch (Exception e) {
            // Log lỗi nhưng không crash app
            android.util.Log.e("CategoryListFragment", "Lỗi showLoading: " + e.getMessage());
        }
    }

    @Override
    public void hideLoading() {
        try {
            if (loadingFragment != null) {
                loadingFragment.hideLoading();
            }
            
            // Backup: cũng thử dismiss fragment nếu có
            if (getChildFragmentManager() != null) {
                LoadingFragment existingFragment = (LoadingFragment) 
                    getChildFragmentManager().findFragmentByTag("LoadingFragment");
                if (existingFragment != null) {
                    existingFragment.forceDismiss();
                }
            }
        } catch (Exception e) {
            // Log lỗi nhưng không crash app
            android.util.Log.e("CategoryListFragment", "Lỗi hideLoading: " + e.getMessage());
        }
    }
    
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
} 