package com.example.clothingshop.ui.admin.position.list;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.clothingshop.databinding.FragmentPositionManagementBinding;
import com.example.clothingshop.domain.model.Position;
import com.example.clothingshop.ui.common.fragment.BaseFragment;

import java.util.List;

public class PositionManagementFragment extends BaseFragment implements PositionManagementAdapter.PositionActionListener {

    private FragmentPositionManagementBinding binding;
    private PositionManagementViewModel viewModel;
    private PositionManagementAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPositionManagementBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    protected void initViews(View view) {
        adapter = new PositionManagementAdapter(requireContext(), this);
        binding.rvPositions.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvPositions.setAdapter(adapter);
    }

    @Override
    protected void setupListeners() {
        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.loadPositions());
        binding.fabAdd.setOnClickListener(v -> navigateToCreate());
    }

    @Override
    protected void observeViewModel() {
        viewModel = new ViewModelProvider(this).get(PositionManagementViewModel.class);
        viewModel.getPositions().observe(getViewLifecycleOwner(), adapter::setItems);
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), l -> binding.swipeRefresh.setRefreshing(l));
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), this::showToast);
    }

    private void navigateToCreate(){
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(((ViewGroup)getView().getParent()).getId(), new com.example.clothingshop.ui.admin.position.create.CreatePositionFragment())
                .addToBackStack(null)
                .commit();
    }

    private void navigateToEdit(String posId){
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(((ViewGroup)getView().getParent()).getId(), com.example.clothingshop.ui.admin.position.edit.EditPositionFragment.newInstance(posId))
                .addToBackStack(null)
                .commit();
    }

    @Override public void onEdit(Position p) { navigateToEdit(p.getId()); }

    @Override public void onDelete(Position p) { viewModel.deletePosition(p.getId()); }

    @Override public void onDestroyView(){ super.onDestroyView(); binding=null; }
} 