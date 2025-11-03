package com.example.clothingshop.ui.customer.product.search;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.clothingshop.databinding.FragmentProductSearchBinding;
import com.example.clothingshop.data.repository.VariantRepository;
import com.example.clothingshop.domain.model.Product;
import com.example.clothingshop.ui.common.adapter.ProductAdapter;
import com.example.clothingshop.ui.customer.product.detail.ProductDetailActivity;

import java.util.ArrayList;

public class ProductSearchFragment extends Fragment {
    private FragmentProductSearchBinding binding;
    private ProductSearchViewModel viewModel;
    private ProductAdapter adapter;
    private VariantRepository variantRepository;

    public static ProductSearchFragment newInstance() {
        return new ProductSearchFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProductSearchBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupViewModel();
        setupUI();
        setupSearch();
        observeViewModel();
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this, 
                new ProductSearchViewModel.Factory(requireContext()))
                .get(ProductSearchViewModel.class);
        binding.setViewModel(viewModel);
        binding.setLifecycleOwner(getViewLifecycleOwner());
        variantRepository = new VariantRepository(requireContext());
    }

    private void setupUI() {
        adapter = new ProductAdapter(product -> navigateToProductDetail(product), variantRepository);
        binding.rvSearchResults.setAdapter(adapter);
        binding.rvSearchResults.setLayoutManager(new GridLayoutManager(requireContext(), 2));
    }
    
    private void setupSearch() {
        // Xử lý sự kiện nhấn nút tìm kiếm trên bàn phím
        binding.etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH
                    || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                performSearch();
                return true;
            }
            return false;
        });
        
        // Xử lý sự kiện xóa text
        binding.tilSearch.setEndIconOnClickListener(v -> {
            binding.etSearch.setText("");
        });
    }

    private void observeViewModel() {
        viewModel.getSearchResults().observe(getViewLifecycleOwner(), products -> {
            adapter.updateItems(products);
        });
        
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), errorMsg -> {
            if (errorMsg != null && !errorMsg.isEmpty()) {
                Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void performSearch() {
        String query = binding.etSearch.getText().toString().trim();
        viewModel.searchProducts(query);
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