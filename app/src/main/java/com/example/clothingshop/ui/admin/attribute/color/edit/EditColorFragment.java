package com.example.clothingshop.ui.admin.attribute.color.edit;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.clothingshop.databinding.FragmentEditColorBinding;
import com.example.clothingshop.domain.model.Color;
import com.example.clothingshop.ui.common.fragment.BaseFragment;

public class EditColorFragment extends BaseFragment {

    private static final String ARG_COLOR_ID = "color_id";

    public static EditColorFragment newInstance(String colorId){
        EditColorFragment f = new EditColorFragment();
        Bundle b = new Bundle(); b.putString(ARG_COLOR_ID, colorId); f.setArguments(b); return f;
    }

    private FragmentEditColorBinding binding;
    private EditColorViewModel viewModel;
    private String colorId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentEditColorBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    protected void initViews(View view) {
        colorId = getArguments()!=null? getArguments().getString(ARG_COLOR_ID):null;
    }

    @Override
    protected void setupListeners() {
        binding.btnUpdate.setOnClickListener(v -> updateColor());
    }

    private void updateColor(){
        String name = binding.etName.getText()!=null? binding.etName.getText().toString().trim():"";
        String code = binding.etCode.getText()!=null? binding.etCode.getText().toString().trim():"";
        if(TextUtils.isEmpty(name)){ binding.tilName.setError("Nhập tên"); return;} else binding.tilName.setError(null);
        if(TextUtils.isEmpty(code)){ binding.tilCode.setError("Nhập mã màu"); return;} else binding.tilCode.setError(null);
        viewModel.updateColor(colorId, name, code);
    }

    @Override
    protected void observeViewModel() {
        viewModel = new ViewModelProvider(this, new EditColorViewModel.Factory(requireActivity().getApplication(), colorId)).get(EditColorViewModel.class);
        viewModel.getColor().observe(getViewLifecycleOwner(), this::bindData);
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), l -> binding.btnUpdate.setEnabled(!l));
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), this::showToast);
        viewModel.getUpdateSuccess().observe(getViewLifecycleOwner(), s -> { if(Boolean.TRUE.equals(s)){ showToast("Cập nhật thành công"); requireActivity().getSupportFragmentManager().popBackStack(); }});
    }

    private void bindData(Color c){ if(c==null) return; binding.etName.setText(c.getName()); binding.etCode.setText(c.getCode()); }

    @Override public void onDestroyView(){ super.onDestroyView(); binding=null; }
} 