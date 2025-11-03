package com.example.clothingshop.ui.admin.position.edit;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.databinding.FragmentEditPositionBinding;
import com.example.clothingshop.domain.model.Position;
import com.example.clothingshop.ui.common.fragment.BaseFragment;

public class EditPositionFragment extends BaseFragment {

    private static final String ARG_POSITION_ID = "position_id";

    public static EditPositionFragment newInstance(String positionId){
        EditPositionFragment f = new EditPositionFragment();
        Bundle b = new Bundle(); b.putString(ARG_POSITION_ID, positionId); f.setArguments(b); return f;
    }

    private FragmentEditPositionBinding binding;
    private EditPositionViewModel viewModel;
    private String positionId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentEditPositionBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    protected void initViews(View view) {
        positionId = getArguments()!=null? getArguments().getString(ARG_POSITION_ID):null;
    }

    @Override
    protected void setupListeners() {
        binding.btnUpdate.setOnClickListener(v -> updatePosition());
    }

    private void updatePosition(){
        String name = binding.etName.getText()!=null? binding.etName.getText().toString().trim():"";
        String desc = binding.etDesc.getText()!=null? binding.etDesc.getText().toString().trim():"";
        if(TextUtils.isEmpty(name)){ binding.tilName.setError("Nhập tên"); return;} else binding.tilName.setError(null);
        if(TextUtils.isEmpty(desc)){ binding.tilDesc.setError("Nhập mô tả"); return;} else binding.tilDesc.setError(null);
        viewModel.updatePosition(positionId, name, desc);
    }

    @Override
    protected void observeViewModel() {
        viewModel = new ViewModelProvider(this, new EditPositionViewModel.Factory(requireActivity().getApplication(), positionId)).get(EditPositionViewModel.class);
        viewModel.getPosition().observe(getViewLifecycleOwner(), this::bindData);
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), l -> binding.btnUpdate.setEnabled(!l));
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), this::showToast);
        viewModel.getUpdateSuccess().observe(getViewLifecycleOwner(), s -> { if(Boolean.TRUE.equals(s)){ showToast("Cập nhật thành công"); requireActivity().getSupportFragmentManager().popBackStack(); }});
    }

    private void bindData(Position p){ if(p==null) return; binding.etName.setText(p.getName()); binding.etDesc.setText(p.getDescription()); }

    @Override public void onDestroyView(){ super.onDestroyView(); binding=null; }
} 